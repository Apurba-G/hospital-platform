package com.hospital.auth.constant;

public final class RateLimitConstants {

    private RateLimitConstants() {}

    // Login endpoint
    public static final int LOGIN_MAX_ATTEMPTS_PER_WINDOW = 5;
    public static final int LOGIN_WINDOW_MINUTES = 1;

    // Forgot-password endpoint
    public static final int FORGOT_PASSWORD_MAX_ATTEMPTS_PER_WINDOW = 3;
    public static final int FORGOT_PASSWORD_WINDOW_MINUTES = 15;

    // Account lockout (LoginAttemptService)
    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final int LOCK_DURATION_MINUTES = 15;
}