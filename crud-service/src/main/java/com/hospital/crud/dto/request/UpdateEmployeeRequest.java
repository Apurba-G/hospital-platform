// src/main/java/com/hospital/crud/dto/request/UpdateEmployeeRequest.java
package com.hospital.crud.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateEmployeeRequest(

        @Size(max = 100)
        String firstName,

        @Size(max = 100)
        String lastName,

        @Email
        @Size(max = 150)
        String email,

        @Size(max = 100)
        String department,

        @Size(max = 100)
        String designation,

        @NotNull(message = "Version is required for updates")
        Integer version
) {}