// src/main/java/com/hospital/crud/dto/response/ApiResponse.java
package com.hospital.crud.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        T data,
        ErrorDetail error,
        Instant timestamp
) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, Instant.now());
    }

    public static <T> ApiResponse<T> fail(String code, String message, String path) {
        return new ApiResponse<>(false, null, new ErrorDetail(code, message, path), Instant.now());
    }

    public record ErrorDetail(String code, String message, String path) {}
}