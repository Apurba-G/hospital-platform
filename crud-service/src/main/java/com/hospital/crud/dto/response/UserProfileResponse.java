// src/main/java/com/hospital/crud/dto/response/UserProfileResponse.java
package com.hospital.crud.dto.response;

import java.util.List;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String username,
        String email,
        List<String> roles,
        String accountStatus
) {
    public static UserProfileResponse unknown(UUID userId) {
        return new UserProfileResponse(
                userId,
                "unknown",
                "unknown",
                List.of(),
                "UNKNOWN"
        );
    }
}