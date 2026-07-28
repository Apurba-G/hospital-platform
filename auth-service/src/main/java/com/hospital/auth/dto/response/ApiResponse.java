package com.hospital.auth.dto.response;

import java.time.Instant;

/**
 * Standard success envelope shared across the platform:
 * { "success": true, "data": {...}, "timestamp": "..." }
 */
public record ApiResponse<T>(
        boolean success,
        T data,
        Instant timestamp
) {
    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(true, data, Instant.now());
    }

    public static <T> ApiResponse<T> success(T data) {
        return of(data);
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return of(data);
    }

    public static <T> ApiResponse<T> message(String message) {
        return of(null);
    }
}