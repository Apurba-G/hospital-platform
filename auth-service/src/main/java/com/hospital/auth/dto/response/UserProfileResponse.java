package com.hospital.auth.dto.response;

import java.util.List;
import java.util.UUID;

/**
 * Mirrors the contract crud-service's AuthServiceClient (Feign) deserializes into.
 * Section 3 Matrix Item 3 of v3 Architecture Spec: Stable inter-service contract.
 */
public record UserProfileResponse(
        UUID id,
        String username,
        String email,
        List<String> roles,
        String accountStatus
) {
    public static UserProfileResponse unknown(UUID userId) {
        return new UserProfileResponse(userId, "unknown", null, List.of(), "UNKNOWN");
    }
}