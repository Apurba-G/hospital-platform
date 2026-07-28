package com.hospital.auth.exception;

import java.time.Instant;

public class AccountLockedException extends RuntimeException {

    public AccountLockedException(Instant lockedUntil) {
        super("Account is locked until " + lockedUntil);
    }

    public AccountLockedException(String message) {
        super(message);
    }
}