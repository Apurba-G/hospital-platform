package com.hospital.auth.controller;

import com.hospital.auth.dto.response.ApiResponse;
import com.hospital.auth.security.SigningKeyProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Manual trigger for key rotation. Allows immediate rotation of RSA signing keys
 * without requiring application redeployments.
 */
@RestController
@RequestMapping("/api/v1/admin/keys")
@RequiredArgsConstructor
@Tag(name = "Admin - Keys", description = "Signing key rotation")
public class KeyAdminController {

    private final SigningKeyProvider signingKeyProvider;

    @Operation(summary = "Rotate signing key", description = "Generates a new active RSA signing key for JWT token issuance and updates JWKS distribution.")
    @PostMapping("/rotate")
    @PreAuthorize("hasAnyAuthority('ROLE_MANAGE', 'ROLE_ADMIN', 'ADMIN', 'KEY_ROTATE')")
    public ResponseEntity<ApiResponse<Map<String, String>>> rotate() {
        SigningKeyProvider.ActiveSigningKey newKey = signingKeyProvider.rotateKey();
        return ResponseEntity.ok(ApiResponse.success("JWT signing key rotated successfully", Map.of("newActiveKid", newKey.kid())));
    }
}