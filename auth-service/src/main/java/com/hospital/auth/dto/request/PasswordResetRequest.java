package com.hospital.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PasswordResetRequest(
        @NotBlank(message = "email is required")
        @Email(message = "email must be valid")
        String email
) {}