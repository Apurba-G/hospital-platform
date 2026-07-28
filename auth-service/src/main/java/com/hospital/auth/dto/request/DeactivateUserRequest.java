package com.hospital.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DeactivateUserRequest(
        @NotBlank(message = "reason is required")
        String reason
) {}