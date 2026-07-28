package com.hospital.auth.service.impl;

import com.hospital.auth.entity.PasswordHistory;
import com.hospital.auth.entity.PasswordResetToken;
import com.hospital.auth.entity.User;
import com.hospital.auth.enums.AccountStatus;
import com.hospital.auth.event.publisher.UserEventPublisher;
import com.hospital.auth.exception.DuplicateResourceException;
import com.hospital.auth.exception.InvalidCredentialsException;
import com.hospital.auth.exception.InvalidTokenException;
import com.hospital.auth.exception.ResourceNotFoundException;
import com.hospital.auth.repository.PasswordHistoryRepository;
import com.hospital.auth.repository.PasswordResetTokenRepository;
import com.hospital.auth.repository.UserRepository;
import com.hospital.auth.service.PasswordService;
import com.hospital.auth.service.TokenService;
import com.hospital.auth.util.TokenHasher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordServiceImpl implements PasswordService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordHistoryRepository passwordHistoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final UserEventPublisher userEventPublisher;

    @Value("${app.security.password.reset-token-ttl-minutes:30}")
    private long resetTokenTtlMinutes;

    @Value("${app.security.password.history-depth:5}")
    private int historyDepth;

    @Override
    @Transactional
    public void requestPasswordReset(String email) {
        if (email == null) {
            return;
        }

        userRepository.findByEmail(email).ifPresent(user -> {
            String rawToken = TokenHasher.generateOpaqueToken();
            passwordResetTokenRepository.save(PasswordResetToken.builder()
                    .userId(user.getId())
                    .tokenHash(TokenHasher.sha256Hex(rawToken))
                    .expiresAt(Instant.now().plusSeconds(resetTokenTtlMinutes * 60))
                    .build());

            log.debug("Password reset token issued for userId={} (delivery handled by notification-service)", user.getId());
        });
    }

    @Override
    @Transactional
    public void confirmPasswordReset(String rawToken, String newPassword) {
        String hash = TokenHasher.sha256Hex(rawToken);
        PasswordResetToken token = passwordResetTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired reset token"));

        if (!token.isValid()) {
            throw new InvalidTokenException("Invalid or expired reset token");
        }

        User user = userRepository.findById(token.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User no longer exists"));

        assertNotRecentlyUsed(user, newPassword);

        recordCurrentPasswordToHistory(user);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        if (user.getAccountStatus() == AccountStatus.PENDING_ACTIVATION) {
            user.setAccountStatus(AccountStatus.ACTIVE);
        }
        userRepository.save(user);

        token.setUsed(true);
        passwordResetTokenRepository.save(token);

        tokenService.revokeAllForUser(user.getId());
        userEventPublisher.publishPasswordReset(user.getId());
    }

    @Override
    @Transactional
    public void changePassword(UUID userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User no longer exists"));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        assertNotRecentlyUsed(user, newPassword);

        recordCurrentPasswordToHistory(user);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        tokenService.revokeAllForUser(userId);
        userEventPublisher.publishPasswordReset(userId);
    }

    private void assertNotRecentlyUsed(User user, String rawNewPassword) {
        if (passwordEncoder.matches(rawNewPassword, user.getPasswordHash())) {
            throw new DuplicateResourceException("New password must be different from the current password");
        }
        List<PasswordHistory> recent = passwordHistoryRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId(), PageRequest.of(0, Math.max(0, historyDepth - 1)));
        for (PasswordHistory ph : recent) {
            if (passwordEncoder.matches(rawNewPassword, ph.getPasswordHash())) {
                throw new DuplicateResourceException("New password matches a recently used password");
            }
        }
    }

    private void recordCurrentPasswordToHistory(User user) {
        passwordHistoryRepository.save(PasswordHistory.builder()
                .userId(user.getId())
                .passwordHash(user.getPasswordHash())
                .build());
    }
}