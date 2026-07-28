package com.hospital.auth.controller;

import com.hospital.auth.dto.request.DeactivateUserRequest;
import com.hospital.auth.dto.response.ApiResponse;
import com.hospital.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

/** Admin-only identity lifecycle actions (Architecture Doc v3 - User Deactivation Saga & Early Revocation). */
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@Tag(name = "Admin - Users", description = "Administrative user lifecycle actions")
public class AdminUserController {

    private final UserService userService;

    @Operation(summary = "Deactivate user", description = "Deactivates a user account, writes to Redis token revocation denylist, and publishes Kafka event.")
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyAuthority('USER_DEACTIVATE', 'ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> deactivateUser(
            @PathVariable UUID id,
            @Valid @RequestBody DeactivateUserRequest request
    ) {
        userService.deactivateUser(id, request.reason());
        return ResponseEntity.ok(ApiResponse.success("User deactivated successfully", Map.of("status", "DEACTIVATED")));
    }
}