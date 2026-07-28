// src/main/java/com/hospital/crud/exception/ResourceNotFoundException.java
package com.hospital.crud.exception;

public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String message) {
        super("RESOURCE_NOT_FOUND", message);
    }
}