// src/main/java/com/hospital/crud/exception/DuplicateResourceException.java
package com.hospital.crud.exception;

public class DuplicateResourceException extends BusinessException {
    public DuplicateResourceException(String message) {
        super("DUPLICATE_RESOURCE", message);
    }
}