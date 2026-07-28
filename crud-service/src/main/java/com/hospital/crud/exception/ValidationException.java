// src/main/java/com/hospital/crud/exception/ValidationException.java
package com.hospital.crud.exception;

public class ValidationException extends BusinessException {
    public ValidationException(String message) {
        super("VALIDATION_ERROR", message);
    }
}