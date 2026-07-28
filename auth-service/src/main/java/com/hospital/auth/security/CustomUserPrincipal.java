package com.hospital.auth.security;

import java.util.Set;
import java.util.UUID;

/**
 * Authenticated principal reconstructed from access token claims.
 */
public record CustomUserPrincipal(
        UUID userId,
        String username,
        Set<String> roles,
        Set<String> permissions
) {}