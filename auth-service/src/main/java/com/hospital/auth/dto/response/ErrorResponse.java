package com.hospital.auth.dto.response;

import java.time.Instant;

/**
 * Standard error envelope shared across the platform:
 * { "success": false, "error": {"code","message","path"}, "timestamp": "..." }
 * This exact shape must be mirrored by every other service (crud-service, etc.)
 * so clients handle errors identically regardless of which service answered.
 */
public record ErrorResponse(
        boolean success,
        ErrorDetail error,
        Instant timestamp
) {
    public record ErrorDetail(String code, String message, String path) {}

    public static ErrorResponse of(String code, String message, String path) {
        return new ErrorResponse(false, new ErrorDetail(code, message, path), Instant.now());
    }
}