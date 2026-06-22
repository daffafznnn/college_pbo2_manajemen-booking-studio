package com.studiobooking.auth;

/**
 * Immutable snapshot of verified Google profile data.
 * Fields map directly to the Google userinfo endpoint response.
 */
public record GoogleProfile(
        String sub,
        String email,
        String name,
        String picture,
        boolean emailVerified
) {}
