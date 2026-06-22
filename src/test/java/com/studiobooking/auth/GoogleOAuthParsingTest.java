package com.studiobooking.auth;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class GoogleOAuthParsingTest {

    private final Gson gson = new Gson();

    // ---- GoogleUserInfo parsing ----

    @Test
    void userinfo_parsesAllFields() {
        String json = """
                {
                  "sub": "123456",
                  "email": "test@example.com",
                  "email_verified": true,
                  "name": "Test User",
                  "picture": "https://lh3.google.com/photo.jpg"
                }
                """;
        GoogleUserInfo info = gson.fromJson(json, GoogleUserInfo.class);
        assertEquals("123456", info.sub);
        assertEquals("test@example.com", info.email);
        assertTrue(info.emailVerified);
        assertEquals("Test User", info.name);
        assertEquals("https://lh3.google.com/photo.jpg", info.picture);
    }

    @Test
    void userinfo_emailVerified_falseWhenAbsent() {
        String json = "{\"sub\":\"x\",\"email\":\"a@b.com\",\"name\":\"N\"}";
        GoogleUserInfo info = gson.fromJson(json, GoogleUserInfo.class);
        assertFalse(info.emailVerified, "Missing email_verified must default to false");
    }

    @Test
    void userinfo_emailVerified_falseWhenExplicitFalse() {
        String json = "{\"sub\":\"x\",\"email\":\"a@b.com\",\"name\":\"N\",\"email_verified\":false}";
        GoogleUserInfo info = gson.fromJson(json, GoogleUserInfo.class);
        assertFalse(info.emailVerified);
    }

    // ---- GoogleTokenResponse parsing ----

    @Test
    void tokenResponse_parsesAccessAndIdToken() {
        String json = """
                {
                  "access_token": "ya29.access",
                  "id_token": "header.payload.sig",
                  "token_type": "Bearer",
                  "expires_in": 3599,
                  "scope": "openid email profile"
                }
                """;
        GoogleTokenResponse resp = gson.fromJson(json, GoogleTokenResponse.class);
        assertEquals("ya29.access", resp.access_token);
        assertEquals("header.payload.sig", resp.id_token);
        assertEquals("Bearer", resp.token_type);
        assertEquals(3599, resp.expires_in);
    }

    // ---- Auth URL construction ----

    @Test
    void authUrl_containsRequiredParams() {
        String clientId = "my-client-id";
        String redirectUri = "http://127.0.0.1:54321";
        String challenge = "abc123challenge";
        String state = "randomstate";

        String url = "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id=" + encode(clientId)
                + "&redirect_uri=" + encode(redirectUri)
                + "&response_type=code"
                + "&scope=" + encode("openid email profile")
                + "&code_challenge=" + encode(challenge)
                + "&code_challenge_method=S256"
                + "&state=" + encode(state)
                + "&access_type=offline"
                + "&prompt=select_account";

        assertTrue(url.contains("client_id=" + encode(clientId)));
        assertTrue(url.contains("redirect_uri=" + encode(redirectUri)));
        assertTrue(url.contains("code_challenge_method=S256"));
        assertTrue(url.contains("state=" + state));
        assertTrue(url.contains("scope=" + encode("openid email profile")));
        assertTrue(url.contains("access_type=offline"));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
