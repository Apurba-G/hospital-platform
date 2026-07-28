package com.hospital.auth.controller;

import com.hospital.auth.dto.request.ChangePasswordRequest;
import com.hospital.auth.dto.request.LoginRequest;
import com.hospital.auth.dto.request.PasswordResetConfirmRequest;
import com.hospital.auth.dto.request.PasswordResetRequest;
import com.hospital.auth.dto.request.RefreshTokenRequest;
import com.hospital.auth.dto.response.ApiResponse;
import com.hospital.auth.dto.response.LoginResponse;
import com.hospital.auth.security.CustomUserPrincipal;
import com.hospital.auth.service.AuthService;
import com.hospital.auth.service.PasswordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Login, session refresh, and password management")
public class AuthController {

    private final AuthService authService;
    private final PasswordService passwordService;

    @Operation(summary = "User login", description = "Authenticates user credentials and issues JWT access/refresh tokens.")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        LoginResponse response = authService.login(request.username(), request.password(), clientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @Operation(summary = "Refresh session", description = "Issues a new JWT access token using a valid refresh token.")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        LoginResponse response = authService.refresh(request.refreshToken());
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @Operation(summary = "User logout", description = "Revokes the active refresh token and adds JWT to Redis revocation denylist.")
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request.refreshToken());
        return ResponseEntity.ok(ApiResponse.of(null));
    }

    @Operation(summary = "Request password reset", description = "Sends a password reset token to the requested email.")
    @PostMapping("/password-reset/request")
    public ResponseEntity<ApiResponse<Map<String, String>>> requestPasswordReset(
            @Valid @RequestBody PasswordResetRequest request
    ) {
        passwordService.requestPasswordReset(request.email());
        return ResponseEntity.ok(ApiResponse.of(Map.of(
                "message", "If that email is registered, a password reset link has been sent"
        )));
    }

    @Operation(summary = "Confirm password reset", description = "Resets user password and revokes active JWT access tokens in Redis.")
    @PostMapping("/password-reset/confirm")
    public ResponseEntity<ApiResponse<Map<String, String>>> confirmPasswordReset(
            @Valid @RequestBody PasswordResetConfirmRequest request
    ) {
        passwordService.confirmPasswordReset(request.token(), request.newPassword());
        return ResponseEntity.ok(ApiResponse.of(Map.of("message", "Password updated successfully")));
    }

    @Operation(summary = "Change password", description = "Changes password for authenticated user and updates Redis revocation denylist.")
    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        passwordService.changePassword(principal.userId(), request.currentPassword(), request.newPassword());
        return ResponseEntity.ok(ApiResponse.of(Map.of("message", "Password updated successfully")));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}