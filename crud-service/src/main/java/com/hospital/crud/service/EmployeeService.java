// src/main/java/com/hospital/crud/service/EmployeeService.java
package com.hospital.crud.service;

import com.hospital.crud.dto.request.CreateEmployeeRequest;
import com.hospital.crud.dto.request.EmployeeStatusUpdateRequest;
import com.hospital.crud.dto.request.UpdateEmployeeRequest;
import com.hospital.crud.dto.response.EmployeeResponse;
import com.hospital.crud.dto.response.EmployeeStatusHistoryResponse;
import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface EmployeeService {

    EmployeeResponse create(CreateEmployeeRequest request, UUID callerUserId);

    EmployeeResponse findById(UUID id);

    EmployeeResponse findByEmployeeCode(String code);

    Page<EmployeeResponse> findAll(String department, EmployeeStatus status, Pageable pageable);

    EmployeeResponse update(UUID id, UpdateEmployeeRequest request, UUID callerUserId);

    void delete(UUID id);

    EmployeeResponse changeStatus(UUID id, EmployeeStatusUpdateRequest request, UUID callerUserId);

    Page<EmployeeStatusHistoryResponse> getStatusHistory(UUID id, Pageable pageable);
}