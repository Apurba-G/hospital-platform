// src/main/java/com/hospital/crud/exception/IllegalStateBusinessException.java
package com.hospital.crud.exception;

public class IllegalStateBusinessException extends BusinessException {
    public IllegalStateBusinessException(String message) {
        super("ILLEGAL_STATE", message);
    }
}