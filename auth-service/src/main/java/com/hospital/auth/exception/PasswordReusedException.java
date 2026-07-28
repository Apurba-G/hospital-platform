package com.hospital.auth.exception;

import org.springframework.http.HttpStatus;

public class PasswordReusedException extends BusinessException {

    public PasswordReusedException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "PASSWORD_REUSED");
    }
}