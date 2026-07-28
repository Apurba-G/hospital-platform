// src/main/java/com/hospital/crud/dto/response/EmployeeSummaryResponse.java
package com.hospital.crud.dto.response;

import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package

import java.util.UUID;

public record EmployeeSummaryResponse(
        UUID id,
        String employeeCode,
        String fullName,
        String department,
        String designation,
        EmployeeStatus status
) {}