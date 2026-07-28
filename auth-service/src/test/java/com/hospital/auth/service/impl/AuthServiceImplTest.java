package com.hospital.auth.service.impl;

import com.hospital.auth.dto.response.LoginResponse;
import com.hospital.auth.entity.User;
import com.hospital.auth.enums.AccountStatus;
import com.hospital.auth.exception.InvalidCredentialsException;
import com.hospital.auth.repository.UserRepository;
import com.hospital.auth.security.LoginAttemptService;
import com.hospital.auth.service.JwtService;
import com.hospital.auth.service.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthServiceImplTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private TokenService tokenService;
    private LoginAttemptService loginAttemptService;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        jwtService = Mockito.mock(JwtService.class);
        tokenService = Mockito.mock(TokenService.class);
        loginAttemptService = Mockito.mock(LoginAttemptService.class);

        authService = new AuthServiceImpl(
                userRepository,
                passwordEncoder,
                jwtService,
                tokenService,
                loginAttemptService
        );
    }

    @Test
    void login_withCorrectPassword_returnsLoginResponse() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("dr_smith")
                .passwordHash("$2a$10$encodedPassword")
                .accountStatus(AccountStatus.ACTIVE)
                .roles(Set.of())
                .build();

        Mockito.when(loginAttemptService.isRateLimited("127.0.0.1")).thenReturn(false);
        Mockito.when(userRepository.findByUsername("dr_smith")).thenReturn(Optional.of(user));
        Mockito.when(passwordEncoder.matches("Password123!", "$2a$10$encodedPassword")).thenReturn(true);
        Mockito.when(jwtService.generateAccessToken(user)).thenReturn("access-token-123");
        Mockito.when(tokenService.issueRefreshToken(user.getId()))
                .thenReturn(new TokenService.IssuedRefreshToken("refresh-token-123", Instant.now().plusSeconds(3600)));

        LoginResponse response = authService.login("dr_smith", "Password123!", "127.0.0.1");

        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("access-token-123");
        assertThat(response.getRefreshToken()).isEqualTo("refresh-token-123");
    }

    @Test
    void login_withIncorrectPassword_throwsInvalidCredentialsException() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("dr_smith")
                .passwordHash("$2a$10$encodedPassword")
                .accountStatus(AccountStatus.ACTIVE)
                .roles(Set.of())
                .build();

        Mockito.when(loginAttemptService.isRateLimited("127.0.0.1")).thenReturn(false);
        Mockito.when(userRepository.findByUsername("dr_smith")).thenReturn(Optional.of(user));
        Mockito.when(passwordEncoder.matches("WrongPassword!", "$2a$10$encodedPassword")).thenReturn(false);

        assertThatThrownBy(() -> authService.login("dr_smith", "WrongPassword!", "127.0.0.1"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}