// src/test/java/com/hospital/crud/validation/EmployeeValidatorTest.java
package com.hospital.crud.validation;

import com.hospital.crud.entity.Employee;
import com.hospital.crud.exception.DuplicateResourceException;
import com.hospital.crud.exception.ValidationException;
import com.hospital.crud.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeValidatorTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private EmployeeValidator validator;

    @BeforeEach
    void setUp() {
        validator = new EmployeeValidator(employeeRepository);
    }

    @Test
    @DisplayName("validateNewEmployee throws exception when email already exists")
    void validateNewEmployee_emailExists_throwsException() {
        when(employeeRepository.existsByEmail("jane.doe@hospital.org")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () ->
                validator.validateNewEmployee("jane.doe@hospital.org", "EMP-1001")
        );
    }

    @Test
    @DisplayName("validateNewEmployee throws exception when employee code already exists")
    void validateNewEmployee_codeExists_throwsException() {
        when(employeeRepository.existsByEmail("jane.doe@hospital.org")).thenReturn(false);
        when(employeeRepository.existsByEmployeeCode("EMP-1001")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () ->
                validator.validateNewEmployee("jane.doe@hospital.org", "EMP-1001")
        );
    }

    @Test
    @DisplayName("validateNewEmployee passes silently when email and code are unique")
    void validateNewEmployee_valid_passes() {
        when(employeeRepository.existsByEmail("jane.doe@hospital.org")).thenReturn(false);
        when(employeeRepository.existsByEmployeeCode("EMP-1001")).thenReturn(false);

        assertDoesNotThrow(() ->
                validator.validateNewEmployee("jane.doe@hospital.org", "EMP-1001")
        );
    }

    @Test
    @DisplayName("validateEmailChange throws exception when email is used by another employee")
    void validateEmailChange_usedByAnother_throwsException() {
        UUID currentId = UUID.randomUUID();
        UUID otherId = UUID.randomUUID();

        Employee otherEmployee = new Employee();
        otherEmployee.setId(otherId);

        when(employeeRepository.findByEmail("john.smith@hospital.org")).thenReturn(Optional.of(otherEmployee));

        assertThrows(DuplicateResourceException.class, () ->
                validator.validateEmailChange("john.smith@hospital.org", currentId)
        );
    }

    @Test
    @DisplayName("validateEmailChange passes when email belongs to same employee")
    void validateEmailChange_sameEmployee_passes() {
        UUID currentId = UUID.randomUUID();

        Employee self = new Employee();
        self.setId(currentId);

        when(employeeRepository.findByEmail("john.smith@hospital.org")).thenReturn(Optional.of(self));

        assertDoesNotThrow(() ->
                validator.validateEmailChange("john.smith@hospital.org", currentId)
        );
    }

    @Test
    @DisplayName("validateEmployeeCode throws exception for malformed code")
    void validateEmployeeCode_invalidFormat_throwsException() {
        assertThrows(ValidationException.class, () -> validator.validateEmployeeCode("INVALID-123"));
        assertThrows(ValidationException.class, () -> validator.validateEmployeeCode(null));
    }

    @Test
    @DisplayName("validateEmployeeCode passes for valid EMP-XXXX format")
    void validateEmployeeCode_validFormat_passes() {
        assertDoesNotThrow(() -> validator.validateEmployeeCode("EMP-1001"));
    }
}