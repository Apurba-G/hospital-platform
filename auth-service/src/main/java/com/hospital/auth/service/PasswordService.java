package com.hospital.auth.service;

import java.util.UUID;

public interface PasswordService {

    /**
     * Always behaves identically whether or not the email exists to avoid leaking registered emails.
     */
    void requestPasswordReset(String email);

    void confirmPasswordReset(String rawToken, String newPassword);

    void changePassword(UUID userId, String currentPassword, String newPassword);
}