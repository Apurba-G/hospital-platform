// src/main/java/com/hospital/crud/exception/DatabaseException.java
package com.hospital.crud.exception;

public class DatabaseException extends BusinessException {
    public DatabaseException(String message) {
        super("DATABASE_ERROR", message);
    }
}