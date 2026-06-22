package com.studiobooking.auth;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PkceUtilTest {

    @Test
    void verifier_is43chars_baseurl_noPadding() {
        String v = PkceUtil.generateCodeVerifier();
        assertEquals(43, v.length());
        assertTrue(v.matches("[A-Za-z0-9_\\-]+"), "Must be Base64URL (no + / =)");
    }

    @Test
    void challenge_matches_s256_of_verifier() throws Exception {
        String verifier = PkceUtil.generateCodeVerifier();
        String challenge = PkceUtil.challengeFor(verifier);

        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(verifier.getBytes(StandardCharsets.US_ASCII));
        String expected = Base64.getUrlEncoder().withoutPadding().encodeToString(digest);

        assertEquals(expected, challenge);
    }

    @Test
    void challenge_has_no_padding() {
        String challenge = PkceUtil.challengeFor(PkceUtil.generateCodeVerifier());
        assertFalse(challenge.contains("="), "challenge must not contain '='");
    }

    @RepeatedTest(5)
    void state_is_unique_and_noPadding() {
        String s1 = PkceUtil.generateState();
        String s2 = PkceUtil.generateState();
        assertNotEquals(s1, s2);
        assertFalse(s1.contains("="));
        assertFalse(s1.contains("+"));
        assertFalse(s1.contains("/"));
    }

    @Test
    void verifiers_are_unique_across_calls() {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            assertTrue(seen.add(PkceUtil.generateCodeVerifier()), "Verifier collision at i=" + i);
        }
    }
}
