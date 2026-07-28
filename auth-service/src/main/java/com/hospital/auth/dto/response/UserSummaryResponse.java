package com.hospital.auth.dto.response;

import java.util.Set;
import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String username,
        Set<String> roles,
        Set<String> permissions
) {}