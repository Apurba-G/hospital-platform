package com.hospital.auth.service;

public interface LoginAttemptService {

    /**
     * Records a failed login attempt for the given username; locks the
     * account once RateLimitConstants.MAX_FAILED_ATTEMPTS is reached.
     */
    void recordFailure(String username);

    /**
     * Clears the failed-attempt counter after a successful login.
     */
    void recordSuccess(String username);

    boolean isLocked(String username);
}