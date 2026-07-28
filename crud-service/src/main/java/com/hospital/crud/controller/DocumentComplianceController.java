// src/main/java/com/hospital/crud/controller/DocumentComplianceController.java
package com.hospital.crud.controller;

import com.hospital.crud.dto.response.ApiResponse;
import com.hospital.crud.dto.response.EmployeeDocumentResponse;
import com.hospital.crud.service.EmployeeDocumentService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/documents")
@Validated
public class DocumentComplianceController {

    private final EmployeeDocumentService documentService;

    public DocumentComplianceController(EmployeeDocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/expiring")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<EmployeeDocumentResponse>> expiringSoon(
            @RequestParam(defaultValue = "30") @Min(1) @Max(365) int withinDays
    ) {
        return ApiResponse.ok(documentService.findExpiringSoon(withinDays));
    }
}