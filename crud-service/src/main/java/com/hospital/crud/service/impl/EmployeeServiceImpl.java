// src/main/java/com/hospital/crud/service/impl/EmployeeServiceImpl.java
package com.hospital.crud.service.impl;

import com.hospital.crud.domain.StatusTransitionValidator;
import com.hospital.crud.dto.request.CreateEmployeeRequest;
import com.hospital.crud.dto.request.EmployeeStatusUpdateRequest;
import com.hospital.crud.dto.request.UpdateEmployeeRequest;
import com.hospital.crud.dto.response.EmployeeResponse;
import com.hospital.crud.dto.response.EmployeeStatusHistoryResponse;
import com.hospital.crud.entity.Employee;
import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import com.hospital.crud.entity.EmployeeStatusHistory;
import com.hospital.crud.event.EmployeeEventPublisher;
import com.hospital.crud.event.EmployeeOnboardedEvent;
import com.hospital.crud.event.EmployeeStatusChangedEvent;
import com.hospital.crud.exception.ConflictException;
import com.hospital.crud.exception.ResourceNotFoundException;
import com.hospital.crud.repository.EmployeeDocumentRepository;
import com.hospital.crud.repository.EmployeeRepository;
import com.hospital.crud.repository.EmployeeStatusHistoryRepository;
import com.hospital.crud.service.EmployeeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository              employeeRepository;
    private final EmployeeStatusHistoryRepository historyRepository;
    private final EmployeeDocumentRepository      documentRepository;
    private final EmployeeEventPublisher          eventPublisher;

    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            EmployeeStatusHistoryRepository historyRepository,
            EmployeeDocumentRepository documentRepository,
            EmployeeEventPublisher eventPublisher
    ) {
        this.employeeRepository = employeeRepository;
        this.historyRepository  = historyRepository;
        this.documentRepository = documentRepository;
        this.eventPublisher     = eventPublisher;
    }

    @Override
    public EmployeeResponse create(CreateEmployeeRequest request, UUID callerUserId) {
        if (employeeRepository.existsByEmail(request.email())) {
            throw new ConflictException("An employee with this email already exists");
        }
        if (employeeRepository.existsByEmployeeCode(request.employeeCode())) {
            throw new ConflictException("Employee code is already in use");
        }

        Employee employee = new Employee();
        employee.setEmployeeCode(request.employeeCode());
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setDepartment(request.department());
        employee.setDesignation(request.designation());
        employee.setStatus(EmployeeStatus.PENDING_ACCOUNT);
        employee.setCreatedBy(callerUserId);
        employee.setUpdatedBy(callerUserId);

        Employee saved = employeeRepository.save(employee);

        eventPublisher.publish(
                EmployeeOnboardedEvent.of(saved.getId(), saved.getEmail(), saved.getDesignation())
        );

        return EmployeeResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse findById(UUID id) {
        return EmployeeResponse.from(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse findByEmployeeCode(String code) {
        return employeeRepository.findByEmployeeCode(code)
                .map(EmployeeResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + code));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> findAll(String department, EmployeeStatus status, Pageable pageable) {
        return employeeRepository.findByFilters(department, status, pageable)
                .map(EmployeeResponse::from);
    }

    @Override
    public EmployeeResponse update(UUID id, UpdateEmployeeRequest request, UUID callerUserId) {
        Employee employee = findOrThrow(id);

        if (employee.getVersion() != request.version()) {
            throw new ConflictException("Employee record was modified by another request — please reload and retry");
        }

        if (request.firstName()   != null) employee.setFirstName(request.firstName());
        if (request.lastName()    != null) employee.setLastName(request.lastName());
        if (request.department()  != null) employee.setDepartment(request.department());
        if (request.designation() != null) employee.setDesignation(request.designation());

        if (request.email() != null && !request.email().equalsIgnoreCase(employee.getEmail())) {
            if (employeeRepository.existsByEmail(request.email())) {
                throw new ConflictException("Email is already used by another employee");
            }
            employee.setEmail(request.email());
        }

        employee.setUpdatedBy(callerUserId);
        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    @Override
    public EmployeeResponse changeStatus(UUID id, EmployeeStatusUpdateRequest request, UUID callerUserId) {
        Employee employee = findOrThrow(id);

        if (employee.getVersion() != request.version()) {
            throw new ConflictException("Employee record was modified by another request — please reload and retry");
        }

        EmployeeStatus from = employee.getStatus();
        EmployeeStatus to   = request.status();

        StatusTransitionValidator.validate(from, to);

        EmployeeStatusHistory history = EmployeeStatusHistory.record(
                employee, from, to, request.reason(), callerUserId
        );
        historyRepository.save(history);

        employee.setStatus(to);
        employee.setUpdatedBy(callerUserId);
        Employee saved = employeeRepository.save(employee);

        eventPublisher.publish(
                EmployeeStatusChangedEvent.of(saved.getId(), from, to, callerUserId)
        );

        return EmployeeResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeStatusHistoryResponse> getStatusHistory(UUID id, Pageable pageable) {
        findOrThrow(id);
        return historyRepository
                .findByEmployeeIdOrderByChangedAtDesc(id, pageable)
                .map(EmployeeStatusHistoryResponse::from);
    }

    @Override
    public void delete(UUID id) {
        Employee employee = findOrThrow(id);

        if (documentRepository.existsByEmployeeIdAndVerifiedTrue(id)) {
            throw new ConflictException(
                    "Employee has verified documents on record. " +
                            "Revoke document verifications before deleting this employee."
            );
        }

        employeeRepository.delete(employee);
    }

    private Employee findOrThrow(UUID id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
    }
}