package com.studiobooking.auth;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.studiobooking.exception.AuthenticationException;
import com.studiobooking.util.EnvConfig;
import javafx.application.HostServices;
import javafx.application.Platform;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Set;

/**
 * Implements Google OAuth2 Authorization Code + PKCE flow for desktop apps.
 *
 * Security layers applied:
 *  1. PKCE S256 — prevents authorization code interception.
 *  2. state parameter — CSRF protection.
 *  3. Loopback 127.0.0.1 — redirect only reachable by local process.
 *  4. Token exchange over TLS back-channel — code never leaves the app.
 *  5. id_token claims validation (iss, aud, exp) — defense-in-depth.
 *  6. email_verified check via userinfo — rejects unverified accounts.
 */
public class GoogleOAuthService {

    private static final String AUTH_ENDPOINT     = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String TOKEN_ENDPOINT    = "https://oauth2.googleapis.com/token";
    private static final String USERINFO_ENDPOINT = "https://openidconnect.googleapis.com/v1/userinfo";
    private static final long   TIMEOUT_SECONDS   = 120;
    private static final Set<String> VALID_ISSUERS = Set.of(
        "accounts.google.com", "https://accounts.google.com");

    private final HostServices hostServices;
    private final String       clientId;
    private final String       clientSecret;
    private final Gson         gson;
    private final HttpClient   httpClient;

    public GoogleOAuthService(HostServices hostServices) {
        this.hostServices = hostServices;
        this.clientId     = EnvConfig.get("CLIENT_ID");
        this.clientSecret = EnvConfig.get("CLIENT_SECRET");
        this.gson         = new Gson();
        this.httpClient   = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        if (clientId.isEmpty() || clientSecret.isEmpty()) {
            throw new AuthenticationException("CLIENT_ID atau CLIENT_SECRET tidak ditemukan di .env");
        }
    }

    /**
     * Runs the full OAuth2 flow and returns a verified {@link GoogleProfile}.
     * Must be called from a background thread (not the FX Application Thread).
     */
    public GoogleProfile authenticate() throws AuthenticationException {
        String codeVerifier  = PkceUtil.generateCodeVerifier();
        String codeChallenge = PkceUtil.challengeFor(codeVerifier);
        String state         = PkceUtil.generateState();

        try (LoopbackReceiver receiver = new LoopbackReceiver()) {
            String redirectUri = receiver.getRedirectUri();
            String authUrl     = buildAuthUrl(redirectUri, codeChallenge, state);

            // HostServices.showDocument is safe to call from any thread in most JFX versions,
            // but Platform.runLater guarantees FX-thread safety unconditionally.
            Platform.runLater(() -> hostServices.showDocument(authUrl));

            Map<String, String> params = receiver.awaitParams(TIMEOUT_SECONDS);

            if (params.containsKey("error")) {
                String desc = params.getOrDefault("error_description", params.get("error"));
                throw new AuthenticationException("Login dibatalkan: " + desc);
            }

            String receivedState = params.get("state");
            if (!state.equals(receivedState)) {
                // CSRF detected — abort immediately.
                throw new AuthenticationException("Keamanan: state tidak cocok. Login dibatalkan.");
            }

            String code = params.get("code");
            if (code == null || code.isBlank()) {
                throw new AuthenticationException("Kode otorisasi tidak diterima dari Google.");
            }

            GoogleTokenResponse tokens = exchangeCode(code, codeVerifier, redirectUri);
            validateIdTokenClaims(tokens.id_token);

            GoogleProfile profile = fetchUserInfo(tokens.access_token);

            if (!profile.emailVerified()) {
                throw new AuthenticationException(
                    "Email akun Google belum terverifikasi. Verifikasi email Anda terlebih dahulu.");
            }

            return profile;

        } catch (IOException e) {
            throw new AuthenticationException("Gagal membuka server loopback: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AuthenticationException("Login diinterupsi.", e);
        }
    }

    // -------------------------------------------------------------------------

    private String buildAuthUrl(String redirectUri, String codeChallenge, String state) {
        return AUTH_ENDPOINT + "?" +
            "client_id="              + encode(clientId)      + "&" +
            "redirect_uri="           + encode(redirectUri)   + "&" +
            "response_type=code"                              + "&" +
            "scope="                  + encode("openid email profile") + "&" +
            "code_challenge="         + encode(codeChallenge) + "&" +
            "code_challenge_method=S256"                      + "&" +
            "state="                  + encode(state)         + "&" +
            "access_type=offline"     + "&" +
            "prompt=select_account";
    }

    private GoogleTokenResponse exchangeCode(String code, String codeVerifier, String redirectUri)
            throws AuthenticationException {
        String body =
            "code="          + encode(code)         + "&" +
            "code_verifier=" + encode(codeVerifier)  + "&" +
            "client_id="     + encode(clientId)      + "&" +
            "client_secret=" + encode(clientSecret)  + "&" +
            "redirect_uri="  + encode(redirectUri)   + "&" +
            "grant_type=authorization_code";

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(TOKEN_ENDPOINT))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();

        String responseBody = send(request, "token exchange");
        GoogleTokenResponse tokens = gson.fromJson(responseBody, GoogleTokenResponse.class);

        if (tokens.access_token == null || tokens.access_token.isBlank()) {
            throw new AuthenticationException("Token tidak valid: " + responseBody);
        }
        return tokens;
    }

    /**
     * Validates id_token claims: iss, aud, exp.
     * Signature trust derives from the TLS back-channel above; claim validation is defense-in-depth.
     */
    private void validateIdTokenClaims(String idToken) throws AuthenticationException {
        if (idToken == null || idToken.isBlank()) {
            throw new AuthenticationException("id_token tidak diterima dari Google.");
        }
        String[] parts = idToken.split("\\.");
        if (parts.length < 2) {
            throw new AuthenticationException("Format id_token tidak valid.");
        }
        try {
            // JWT payload is Base64URL-encoded (no padding)
            byte[] payloadBytes = Base64.getUrlDecoder().decode(padBase64(parts[1]));
            JsonObject payload = JsonParser.parseString(
                new String(payloadBytes, StandardCharsets.UTF_8)).getAsJsonObject();

            String iss = payload.has("iss") ? payload.get("iss").getAsString() : "";
            if (!VALID_ISSUERS.contains(iss)) {
                throw new AuthenticationException("id_token issuer tidak dikenal: " + iss);
            }

            String aud = payload.has("aud") ? payload.get("aud").getAsString() : "";
            if (!clientId.equals(aud)) {
                throw new AuthenticationException("id_token audience tidak cocok.");
            }

            long exp = payload.has("exp") ? payload.get("exp").getAsLong() : 0;
            if (Instant.now().getEpochSecond() > exp) {
                throw new AuthenticationException("id_token sudah kedaluwarsa.");
            }
        } catch (IllegalArgumentException e) {
            throw new AuthenticationException("Gagal mendekode id_token: " + e.getMessage(), e);
        }
    }

    private GoogleProfile fetchUserInfo(String accessToken) throws AuthenticationException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(USERINFO_ENDPOINT))
            .header("Authorization", "Bearer " + accessToken)
            .GET()
            .build();

        String body = send(request, "userinfo");
        GoogleUserInfo info = gson.fromJson(body, GoogleUserInfo.class);

        if (info.sub == null || info.sub.isBlank()) {
            throw new AuthenticationException("Data profil Google tidak lengkap.");
        }
        return new GoogleProfile(info.sub, info.email, info.name, info.picture, info.emailVerified);
    }

    private String send(HttpRequest request, String context) throws AuthenticationException {
        try {
            HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new AuthenticationException(
                    "Google API error (" + context + "): HTTP " +
                    response.statusCode() + " — " + response.body());
            }
            return response.body();
        } catch (IOException e) {
            throw new AuthenticationException("Koneksi ke Google gagal (" + context + "): " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AuthenticationException("Request ke Google diinterupsi.", e);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /** Base64URL tokens from JWTs may lack padding — add it so the decoder is happy. */
    private static String padBase64(String s) {
        int pad = (4 - s.length() % 4) % 4;
        return s + "=".repeat(pad);
    }
}
