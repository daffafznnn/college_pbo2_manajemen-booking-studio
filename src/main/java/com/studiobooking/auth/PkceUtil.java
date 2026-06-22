package com.studiobooking.auth;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * PKCE (RFC 7636) utilities for OAuth2 Authorization Code flow.
 * code_verifier → 32 random bytes, Base64URL-encoded (no padding) = 43 chars.
 * code_challenge = BASE64URL(SHA256(ASCII(code_verifier))), no padding.
 */
public final class PkceUtil {

    private static final SecureRandom RANDOM      = new SecureRandom();
    private static final int          VERIFIER_BYTES = 32;
    private static final int          STATE_BYTES    = 16;

    private PkceUtil() {}

    public static String generateCodeVerifier() {
        byte[] bytes = new byte[VERIFIER_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** S256 challenge: BASE64URL(SHA256(verifier)). */
    public static String challengeFor(String codeVerifier) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(codeVerifier.getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed by the Java spec to be present.
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    /** CSRF state token: 16 random bytes, Base64URL-encoded. */
    public static String generateState() {
        byte[] bytes = new byte[STATE_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
