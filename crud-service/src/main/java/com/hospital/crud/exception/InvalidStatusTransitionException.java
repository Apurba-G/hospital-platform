// src/main/java/com/hospital/crud/exception/InvalidStatusTransitionException.java
package com.hospital.crud.exception;

public class InvalidStatusTransitionException extends BusinessException {
    public InvalidStatusTransitionException(String message) {
        super("INVALID_STATUS_TRANSITION", message);
    }
}