// src/main/java/com/hospital/crud/service/EmployeeDocumentService.java
package com.hospital.crud.service;

import com.hospital.crud.dto.request.UploadDocumentRequest;
import com.hospital.crud.dto.request.VerifyDocumentRequest;
import com.hospital.crud.dto.response.EmployeeDocumentResponse;

import java.util.List;
import java.util.UUID;

public interface EmployeeDocumentService {

    EmployeeDocumentResponse upload(UUID employeeId, UploadDocumentRequest request, UUID callerUserId);

    List<EmployeeDocumentResponse> findAllForEmployee(UUID employeeId);

    EmployeeDocumentResponse findById(UUID employeeId, UUID documentId);

    EmployeeDocumentResponse verify(UUID employeeId, UUID documentId, VerifyDocumentRequest request);

    List<EmployeeDocumentResponse> findExpiringSoon(int withinDays);

    void delete(UUID employeeId, UUID documentId);
}