// src/main/java/com/hospital/crud/controller/EmployeeDocumentController.java
package com.hospital.crud.controller;

import com.hospital.crud.dto.request.UploadDocumentRequest;
import com.hospital.crud.dto.request.VerifyDocumentRequest;
import com.hospital.crud.dto.response.ApiResponse;
import com.hospital.crud.dto.response.EmployeeDocumentResponse;
import com.hospital.crud.service.EmployeeDocumentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employees/{employeeId}/documents")
public class EmployeeDocumentController {

    private final EmployeeDocumentService documentService;

    public EmployeeDocumentController(EmployeeDocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ApiResponse<EmployeeDocumentResponse> upload(
            @PathVariable UUID employeeId,
            @Valid @RequestBody UploadDocumentRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ApiResponse.ok(documentService.upload(employeeId, request, extractCallerId(jwt)));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('EMPLOYEE_READ')")
    public ApiResponse<List<EmployeeDocumentResponse>> listAll(
            @PathVariable UUID employeeId
    ) {
        return ApiResponse.ok(documentService.findAllForEmployee(employeeId));
    }

    @GetMapping("/{documentId}")
    @PreAuthorize("hasAuthority('EMPLOYEE_READ')")
    public ApiResponse<EmployeeDocumentResponse> getOne(
            @PathVariable UUID employeeId,
            @PathVariable UUID documentId
    ) {
        return ApiResponse.ok(documentService.findById(employeeId, documentId));
    }

    @PatchMapping("/{documentId}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<EmployeeDocumentResponse> verify(
            @PathVariable UUID employeeId,
            @PathVariable UUID documentId,
            @Valid @RequestBody VerifyDocumentRequest request
    ) {
        return ApiResponse.ok(documentService.verify(employeeId, documentId, request));
    }

    @DeleteMapping("/{documentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public void delete(
            @PathVariable UUID employeeId,
            @PathVariable UUID documentId
    ) {
        documentService.delete(employeeId, documentId);
    }

    private UUID extractCallerId(Jwt jwt) {
        if (jwt == null) return null;
        String sub = jwt.getSubject();
        if (sub != null) {
            try {
                return UUID.fromString(sub);
            } catch (IllegalArgumentException ignored) {
            }
        }
        String userIdClaim = jwt.getClaimAsString("user_id");
        if (userIdClaim != null) {
            return UUID.fromString(userIdClaim);
        }
        return null;
    }
}