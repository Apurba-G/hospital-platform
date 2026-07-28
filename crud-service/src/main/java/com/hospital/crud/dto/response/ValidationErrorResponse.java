// src/main/java/com/hospital/crud/dto/response/ValidationErrorResponse.java
package com.hospital.crud.dto.response;

import java.time.Instant;
import java.util.List;

public record ValidationErrorResponse(
        boolean success,
        String code,
        String message,
        List<FieldError> errors,
        String path,
        Instant timestamp
) {
    public record FieldError(String field, String message, Object rejectedValue) {}

    public static ValidationErrorResponse of(String path, List<FieldError> errors) {
        return new ValidationErrorResponse(
                false,
                "VALIDATION_ERROR",
                "One or more fields failed validation",
                errors,
                path,
                Instant.now()
        );
    }
}