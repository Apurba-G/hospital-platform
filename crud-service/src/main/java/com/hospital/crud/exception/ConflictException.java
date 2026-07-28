// src/main/java/com/hospital/crud/exception/ConflictException.java
package com.hospital.crud.exception;

public class ConflictException extends BusinessException {
    public ConflictException(String message) {
        super("CONFLICT", message);
    }
}