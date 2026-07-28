package com.hospital.auth.service.impl;

import com.hospital.auth.dto.response.LoginResponse;
import com.hospital.auth.dto.response.UserSummaryResponse;
import com.hospital.auth.entity.User;
import com.hospital.auth.enums.AccountStatus;
import com.hospital.auth.exception.AccountLockedException;
import com.hospital.auth.exception.AccountNotActiveException;
import com.hospital.auth.exception.InvalidCredentialsException;
import com.hospital.auth.exception.RateLimitExceededException;
import com.hospital.auth.repository.UserRepository;
import com.hospital.auth.security.LoginAttemptService;
import com.hospital.auth.service.AuthService;
import com.hospital.auth.service.JwtService;
import com.hospital.auth.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenService tokenService;
    private final LoginAttemptService loginAttemptService;

    @Value("${app.jwt.access-token-ttl-seconds:900}")
    private long accessTokenTtlSeconds;

    @Value("${app.security.lockout.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.security.lockout.lockout-duration-minutes:15}")
    private long lockoutDurationMinutes;

    @Override
    @Transactional
    public LoginResponse login(String username, String rawPassword, String clientIp) {
        if (loginAttemptService.isRateLimited(clientIp)) {
            throw new RateLimitExceededException("Too many login attempts from this address - try again later");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    loginAttemptService.recordAttempt(clientIp);
                    return new InvalidCredentialsException("Invalid username or password");
                });

        if (user.isLocked()) {
            loginAttemptService.recordAttempt(clientIp);
            throw new AccountLockedException(user.getLockedUntil());
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE && user.getAccountStatus() != AccountStatus.LOCKED) {
            loginAttemptService.recordAttempt(clientIp);
            throw new AccountNotActiveException("This account cannot sign in (status: " + user.getAccountStatus() + ")");
        }

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            user.registerFailedLogin(maxFailedAttempts, lockoutDurationMinutes);
            userRepository.save(user);
            loginAttemptService.recordAttempt(clientIp);
            throw new InvalidCredentialsException("Invalid username or password");
        }

        user.registerSuccessfulLogin();
        userRepository.save(user);
        loginAttemptService.clearAttempts(clientIp);

        return issueLoginResponse(user);
    }

    @Override
    @Transactional
    public LoginResponse refresh(String rawRefreshToken) {
        TokenService.ValidatedRefreshToken rotated = tokenService.validateAndRotate(rawRefreshToken);

        User user = userRepository.findById(rotated.userId())
                .orElseThrow(() -> new AccountNotActiveException("Account no longer exists"));

        if (!user.isActive()) {
            throw new AccountNotActiveException("This account cannot sign in (status: " + user.getAccountStatus() + ")");
        }

        String accessToken = jwtService.generateAccessToken(user);
        UserSummaryResponse summary = toSummary(user);
        return LoginResponse.bearer(accessToken, rotated.newRawToken(), accessTokenTtlSeconds, summary);
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        tokenService.revoke(rawRefreshToken);
    }

    private LoginResponse issueLoginResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        TokenService.IssuedRefreshToken refreshToken = tokenService.issueRefreshToken(user.getId());
        UserSummaryResponse summary = toSummary(user);
        return LoginResponse.bearer(accessToken, refreshToken.rawToken(), accessTokenTtlSeconds, summary);
    }

    private UserSummaryResponse toSummary(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getUsername(),
                user.roleNames(),
                user.permissionNames()
        );
    }
}