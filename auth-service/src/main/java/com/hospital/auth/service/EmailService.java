package com.hospital.auth.service;

public interface EmailService {

    void sendPasswordResetEmail(String toEmail, String username, String resetToken);

    void sendAccountLockedEmail(String toEmail, String username);
}