package com.hospital.auth.service;

import java.time.Instant;
import java.util.UUID;

public interface TokenService {

    IssuedRefreshToken issueRefreshToken(UUID userId);

    ValidatedRefreshToken validateAndRotate(String rawToken);

    void revoke(String rawToken);

    void revokeAllForUser(UUID userId);

    record IssuedRefreshToken(String rawToken, Instant expiresAt) {}

    record ValidatedRefreshToken(UUID userId, String newRawToken, Instant newExpiresAt) {}
}