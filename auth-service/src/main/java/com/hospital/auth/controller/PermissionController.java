package com.hospital.auth.controller;

import com.hospital.auth.constant.ApiConstants;
import com.hospital.auth.dto.request.CreatePermissionRequest;
import com.hospital.auth.dto.request.UpdatePermissionRequest;
import com.hospital.auth.dto.response.ApiResponse;
import com.hospital.auth.dto.response.PermissionResponse;
import com.hospital.auth.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiConstants.PERMISSIONS_BASE)
@RequiredArgsConstructor
@Tag(name = "Permissions", description = "RBAC permission administration")
public class PermissionController {

    private final PermissionService permissionService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('PERMISSION_WRITE', 'ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Create a new permission")
    public ResponseEntity<ApiResponse<PermissionResponse>> create(@Valid @RequestBody CreatePermissionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(permissionService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERMISSION_WRITE', 'ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Update an existing permission")
    public ResponseEntity<ApiResponse<PermissionResponse>> update(@PathVariable UUID id,
                                                                  @Valid @RequestBody UpdatePermissionRequest request) {
        return ResponseEntity.ok(ApiResponse.success(permissionService.update(id, request)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERMISSION_READ', 'ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Get a permission by id")
    public ResponseEntity<ApiResponse<PermissionResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(permissionService.getById(id)));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERMISSION_READ', 'ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "List all permissions")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(permissionService.getAll()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERMISSION_WRITE', 'ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Delete a permission")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        permissionService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Permission deleted"));
    }
}