// src/main/java/com/hospital/crud/service/impl/EmployeeDocumentServiceImpl.java
package com.hospital.crud.service.impl;

import com.hospital.crud.dto.request.UploadDocumentRequest;
import com.hospital.crud.dto.request.VerifyDocumentRequest;
import com.hospital.crud.dto.response.EmployeeDocumentResponse;
import com.hospital.crud.entity.Employee;
import com.hospital.crud.entity.EmployeeDocument;
import com.hospital.crud.exception.ConflictException;
import com.hospital.crud.exception.ResourceNotFoundException;
import com.hospital.crud.repository.EmployeeDocumentRepository;
import com.hospital.crud.repository.EmployeeRepository;
import com.hospital.crud.service.EmployeeDocumentService;
import com.hospital.crud.storage.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class EmployeeDocumentServiceImpl implements EmployeeDocumentService {

    private final EmployeeDocumentRepository documentRepository;
    private final EmployeeRepository         employeeRepository;
    private final StorageService             storageService;

    public EmployeeDocumentServiceImpl(
            EmployeeDocumentRepository documentRepository,
            EmployeeRepository employeeRepository,
            StorageService storageService
    ) {
        this.documentRepository = documentRepository;
        this.employeeRepository = employeeRepository;
        this.storageService     = storageService;
    }

    @Override
    public EmployeeDocumentResponse upload(
            UUID employeeId,
            UploadDocumentRequest request,
            UUID callerUserId
    ) {
        Employee employee = findEmployeeOrThrow(employeeId);

        String type = request.documentType().toUpperCase(Locale.ROOT);

        if (documentRepository.existsByEmployeeIdAndDocumentType(employeeId, type)) {
            throw new ConflictException(
                    "A " + type + " document already exists for this employee. " +
                            "Delete the existing one before uploading a replacement."
            );
        }

        EmployeeDocument doc = EmployeeDocument.of(
                employee,
                type,
                request.fileRef(),
                request.expiryDate(),
                callerUserId
        );

        return toResponse(documentRepository.save(doc));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDocumentResponse> findAllForEmployee(UUID employeeId) {
        findEmployeeOrThrow(employeeId);
        return documentRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDocumentResponse findById(UUID employeeId, UUID documentId) {
        return toResponse(findDocOrThrow(employeeId, documentId));
    }

    @Override
    public EmployeeDocumentResponse verify(
            UUID employeeId,
            UUID documentId,
            VerifyDocumentRequest request
    ) {
        EmployeeDocument doc = findDocOrThrow(employeeId, documentId);
        doc.setVerified(request.verified());
        return toResponse(documentRepository.save(doc));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDocumentResponse> findExpiringSoon(int withinDays) {
        LocalDate to = LocalDate.now().plusDays(withinDays);
        return documentRepository.findExpiringSoon(to)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public void delete(UUID employeeId, UUID documentId) {
        EmployeeDocument doc = findDocOrThrow(employeeId, documentId);

        if (doc.isVerified()) {
            throw new ConflictException(
                    "Verified documents cannot be deleted. " +
                            "Revoke verification first before removing the document."
            );
        }

        storageService.delete(doc.getFileRef());
        documentRepository.delete(doc);
    }

    private Employee findEmployeeOrThrow(UUID employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + employeeId));
    }

    private EmployeeDocument findDocOrThrow(UUID employeeId, UUID documentId) {
        EmployeeDocument doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));

        if (!doc.getEmployee().getId().equals(employeeId)) {
            throw new ResourceNotFoundException("Document not found: " + documentId);
        }
        return doc;
    }

    private EmployeeDocumentResponse toResponse(EmployeeDocument doc) {
        return EmployeeDocumentResponse.from(doc, storageService.generateDownloadUrl(doc.getFileRef()));
    }
}