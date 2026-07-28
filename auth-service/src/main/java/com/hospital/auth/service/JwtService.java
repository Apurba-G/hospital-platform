package com.hospital.auth.service;

import com.hospital.auth.entity.User;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public interface JwtService {

    /** Signs a new short-lived access token for the given user with the current active key. */
    String generateAccessToken(User user);

    /** Validates signature, issuer, expiry, and revocation list, returning decoded claims. */
    DecodedAccessToken validateAndParse(String token);

    record DecodedAccessToken(
            UUID userId,
            String username,
            Set<String> roles,
            Set<String> permissions,
            String jti,
            Instant expiresAt
    ) {}
}