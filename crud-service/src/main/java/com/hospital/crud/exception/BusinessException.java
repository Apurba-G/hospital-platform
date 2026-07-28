// src/main/java/com/hospital/crud/exception/BusinessException.java
package com.hospital.crud.exception;

public class BusinessException extends RuntimeException {
    private final String code;

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() { return code; }
}