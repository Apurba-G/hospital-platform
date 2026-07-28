// src/main/java/com/hospital/crud/dto/request/CreateEmployeeRequest.java
package com.hospital.crud.dto.request;

import com.hospital.crud.constant.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateEmployeeRequest(

        @NotBlank(message = "Employee code is required")
        @Size(max = ValidationConstants.CODE_MAX_LENGTH)
        @Pattern(regexp = ValidationConstants.EMPLOYEE_CODE_PATTERN, message = ValidationConstants.EMPLOYEE_CODE_MSG)
        String employeeCode,

        @NotBlank(message = "First name is required")
        @Size(max = ValidationConstants.NAME_MAX_LENGTH)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = ValidationConstants.NAME_MAX_LENGTH)
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email address")
        @Size(max = ValidationConstants.EMAIL_MAX_LENGTH)
        String email,

        @Size(max = ValidationConstants.DEPARTMENT_MAX_LENGTH)
        String department,

        @Size(max = ValidationConstants.DESIGNATION_MAX_LENGTH)
        String designation
) {}