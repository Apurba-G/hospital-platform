package com.hospital.auth.service.impl;

import com.hospital.auth.dto.request.ForgotPasswordRequest;
import com.hospital.auth.dto.request.ResetPasswordRequest;
import com.hospital.auth.dto.response.PasswordResponse;
import com.hospital.auth.entity.PasswordHistory;
import com.hospital.auth.entity.PasswordResetToken;
import com.hospital.auth.entity.User;
import com.hospital.auth.exception.InvalidTokenException;
import com.hospital.auth.exception.TokenExpiredException;
import com.hospital.auth.repository.PasswordHistoryRepository;
import com.hospital.auth.repository.PasswordResetTokenRepository;
import com.hospital.auth.repository.UserRepository;
import com.hospital.auth.service.EmailService;
import com.hospital.auth.service.PasswordResetService;
import com.hospital.auth.service.RefreshTokenService;
import com.hospital.auth.validation.PasswordValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final int RESET_TOKEN_VALIDITY_MINUTES = 30;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordHistoryRepository passwordHistoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordValidator passwordValidator;
    private final EmailService emailService;
    private final RefreshTokenService refreshTokenService;

    @Override
    @Transactional
    public void requestReset(ForgotPasswordRequest request) {
        if (request == null || request.getEmail() == null) {
            return;
        }

        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
            String rawToken = UUID.randomUUID().toString();
            Instant expiresAt = Instant.now().plusSeconds(RESET_TOKEN_VALIDITY_MINUTES * 60L);

            PasswordResetToken token = PasswordResetToken.builder()
                    .userId(user.getId())
                    .tokenHash(sha256(rawToken))
                    .expiresAt(expiresAt)
                    .used(false)
                    .build();
            passwordResetTokenRepository.save(token);

            emailService.sendPasswordResetEmail(user.getEmail(), user.getUsername(), rawToken);
        });
    }

    @Override
    @Transactional
    public PasswordResponse reset(ResetPasswordRequest request) {
        String tokenHash = sha256(request.getToken());
        PasswordResetToken token = passwordResetTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidTokenException("Invalid or unknown reset token"));

        if (token.isUsed()) {
            throw new InvalidTokenException("This reset token has already been used");
        }
        if (token.getExpiresAt() != null && token.getExpiresAt().isBefore(Instant.now())) {
            throw new TokenExpiredException("This reset token has expired");
        }

        passwordValidator.validateOrThrow(request.getNewPassword());

        User user = userRepository.findById(token.getUserId())
                .orElseThrow(() -> new InvalidTokenException("Associated user no longer exists"));

        String newHash = passwordEncoder.encode(request.getNewPassword());
        user.setPasswordHash(newHash);
        user.registerSuccessfulLogin();
        userRepository.save(user);

        passwordHistoryRepository.save(PasswordHistory.builder()
                .userId(user.getId())
                .passwordHash(newHash)
                .build());

        token.setUsed(true);
        passwordResetTokenRepository.save(token);

        refreshTokenService.revokeAllForUser(user.getId());

        return PasswordResponse.builder()
                .success(true)
                .message("Password reset successfully. Please log in with your new password.")
                .build();
    }

    private String sha256(String value) {
        if (value == null) {
            return "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new InvalidTokenException("Unable to process token");
        }
    }
}