package com.hospital.auth.service.impl;

import com.hospital.auth.constant.RateLimitConstants;
import com.hospital.auth.entity.User;
import com.hospital.auth.repository.UserRepository;
import com.hospital.auth.service.EmailService;
import com.hospital.auth.service.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j // <--- Correct Lombok SLF4J Annotation
@Service
@RequiredArgsConstructor
public class LoginAttemptServiceImpl implements LoginAttemptService {

    private final UserRepository userRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public void recordFailure(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            boolean wasLockedBefore = user.isLocked();
            user.registerFailedLogin(RateLimitConstants.MAX_FAILED_ATTEMPTS, RateLimitConstants.LOCK_DURATION_MINUTES);

            if (!wasLockedBefore && user.isLocked()) {
                log.warn("Account locked for user {} after {} failed attempts", username, user.getFailedLoginAttempts());
                emailService.sendAccountLockedEmail(user.getEmail(), user.getUsername());
            }

            userRepository.save(user);
        });
    }

    @Override
    @Transactional
    public void recordSuccess(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            if (user.getFailedLoginAttempts() > 0 || user.getLockedUntil() != null) {
                user.registerSuccessfulLogin();
                userRepository.save(user);
            }
        });
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isLocked(String username) {
        return userRepository.findByUsername(username)
                .map(User::isLocked)
                .orElse(false);
    }
}