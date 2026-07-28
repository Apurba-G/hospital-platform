// src/main/java/com/hospital/crud/dto/response/EmployeeDocumentResponse.java
package com.hospital.crud.dto.response;

import com.hospital.crud.entity.EmployeeDocument;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record EmployeeDocumentResponse(
        UUID id,
        UUID employeeId,
        String documentType,
        String downloadUrl,
        LocalDate expiryDate,
        boolean verified,
        Instant uploadedAt,
        UUID uploadedBy
) {
    public static EmployeeDocumentResponse from(EmployeeDocument doc, String downloadUrl) {
        return new EmployeeDocumentResponse(
                doc.getId(),
                doc.getEmployee() != null ? doc.getEmployee().getId() : null,
                doc.getDocumentType(),
                downloadUrl,
                doc.getExpiryDate(),
                doc.isVerified(),
                doc.getUploadedAt(),
                doc.getUploadedBy()
        );
    }
}