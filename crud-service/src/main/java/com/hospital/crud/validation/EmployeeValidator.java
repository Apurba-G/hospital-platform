// src/main/java/com/hospital/crud/validation/EmployeeValidator.java
package com.hospital.crud.validation;

import com.hospital.crud.exception.DuplicateResourceException;
import com.hospital.crud.exception.ValidationException;
import com.hospital.crud.repository.EmployeeRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class EmployeeValidator {

    private final EmployeeRepository employeeRepository;

    public EmployeeValidator(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public void validateNewEmployee(String email, String employeeCode) {
        if (employeeRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "An employee with email '" + email + "' already exists"
            );
        }
        if (employeeRepository.existsByEmployeeCode(employeeCode)) {
            throw new DuplicateResourceException(
                    "Employee code '" + employeeCode + "' is already in use"
            );
        }
    }

    public void validateEmailChange(String newEmail, UUID excludeEmployeeId) {
        employeeRepository.findByEmail(newEmail).ifPresent(existing -> {
            if (!existing.getId().equals(excludeEmployeeId)) {
                throw new DuplicateResourceException(
                        "Email '" + newEmail + "' is already used by another employee"
                );
            }
        });
    }

    public void validateEmployeeCode(String code) {
        if (code == null || !code.matches("^EMP-\\d{4,}$")) {
            throw new ValidationException(
                    "Employee code must follow the format EMP-XXXX (e.g. EMP-1042)"
            );
        }
    }
}