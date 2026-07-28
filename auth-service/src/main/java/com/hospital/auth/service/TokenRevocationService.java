package com.hospital.auth.service;

import java.time.Duration;
import java.util.UUID;

/**
 * Shared Redis Token Denylist service interface.
 * Section 1.3 of v3 Architecture Spec (Fix #2).
 */
public interface TokenRevocationService {

    void revokeUserSessions(UUID userId, Duration ttl);

    void revokeToken(String jti, Duration ttl);

    boolean isRevoked(UUID userId);

    boolean isTokenRevoked(String jti);
}