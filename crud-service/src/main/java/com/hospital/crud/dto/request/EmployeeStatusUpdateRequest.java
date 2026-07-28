// src/main/java/com/hospital/crud/dto/request/EmployeeStatusUpdateRequest.java
package com.hospital.crud.dto.request;

import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmployeeStatusUpdateRequest(

        @NotNull(message = "Target status is required")
        EmployeeStatus status,

        @Size(max = 255)
        String reason,

        @NotNull(message = "Version is required")
        Integer version
) {}