// src/main/java/com/hospital/crud/dto/request/EmployeeSearchRequest.java
package com.hospital.crud.dto.request;

import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import jakarta.validation.constraints.Size;

public record EmployeeSearchRequest(

        @Size(max = 100)
        String name,            // matches first or last name (ILIKE)

        @Size(max = 100)
        String department,

        @Size(max = 100)
        String designation,

        EmployeeStatus status,

        @Size(max = 150)
        String email
) {}