package com.hospital.auth.controller;

import com.hospital.auth.dto.response.ApiResponse;
import com.hospital.auth.dto.response.UserProfileResponse;
import com.hospital.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Inter-service REST endpoint called by crud-service's AuthServiceClient (Feign).
 * Section 3 of v3 Architecture Spec: crud-service fetches user profile via OpenFeign.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile introspection")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get user profile by ID", description = "Feigned by crud-service and invoked by users/admins for user profile introspection.")
    @GetMapping("/{userId}")
    @PreAuthorize("(isAuthenticated() and #userId.toString().equals(principal?.userId?.toString())) " +
            "or hasAnyAuthority('USER_READ', 'SERVICE_INTROSPECT', 'ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getUserProfile(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.of(userService.getUserProfile(userId)));
    }
}