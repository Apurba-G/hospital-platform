// src/test/java/com/hospital/crud/mapper/EmployeeMapperTest.java
package com.hospital.crud.mapper;

import com.hospital.crud.dto.request.CreateEmployeeRequest;
import com.hospital.crud.dto.request.UpdateEmployeeRequest;
import com.hospital.crud.dto.response.EmployeeResponse;
import com.hospital.crud.dto.response.EmployeeSummaryResponse;
import com.hospital.crud.entity.Employee;
import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeeMapperTest {

    private final EmployeeMapper mapper = new EmployeeMapper();

    @Test
    void toEntityMapsAllFieldsAndDefaultsStatus() {
        CreateEmployeeRequest request = new CreateEmployeeRequest(
                "EMP-4001", "Nina", "Kapoor", "nina.kapoor@hospital.org", "Neurology", "Consultant"
        );

        Employee entity = mapper.toEntity(request);

        assertThat(entity.getEmployeeCode()).isEqualTo("EMP-4001");
        assertThat(entity.getFirstName()).isEqualTo("Nina");
        assertThat(entity.getLastName()).isEqualTo("Kapoor");
        assertThat(entity.getEmail()).isEqualTo("nina.kapoor@hospital.org");
        assertThat(entity.getDepartment()).isEqualTo("Neurology");
        assertThat(entity.getDesignation()).isEqualTo("Consultant");
        assertThat(entity.getStatus()).isEqualTo(EmployeeStatus.PENDING_ACCOUNT);
    }

    @Test
    void applyUpdateOnlyOverwritesNonNullFields() {
        Employee entity = new Employee();
        entity.setFirstName("Original");
        entity.setLastName("Name");
        entity.setDepartment("Cardiology");
        entity.setDesignation("Nurse");
        entity.setEmail("original@hospital.org");

        UpdateEmployeeRequest partialUpdate = new UpdateEmployeeRequest(
                "Updated", null, null, "Oncology", null, 1
        );

        mapper.applyUpdate(partialUpdate, entity);

        assertThat(entity.getFirstName()).isEqualTo("Updated");
        assertThat(entity.getLastName()).isEqualTo("Name");
        assertThat(entity.getDepartment()).isEqualTo("Oncology");
        assertThat(entity.getDesignation()).isEqualTo("Nurse");
        assertThat(entity.getEmail()).isEqualTo("original@hospital.org");
    }

    @Test
    void toResponseMapsFullEmployeeDetail() {
        Employee entity = new Employee();
        entity.setEmployeeCode("EMP-4002");
        entity.setFirstName("Raj");
        entity.setLastName("Patel");
        entity.setEmail("raj.patel@hospital.org");
        entity.setDepartment("ER");
        entity.setDesignation("Doctor");
        entity.setStatus(EmployeeStatus.ACTIVE);

        EmployeeResponse response = mapper.toResponse(entity);

        assertThat(response.employeeCode()).isEqualTo("EMP-4002");
        assertThat(response.status()).isEqualTo(EmployeeStatus.ACTIVE);
    }

    @Test
    void toSummaryConcatenatesFullName() {
        Employee entity = new Employee();
        entity.setEmployeeCode("EMP-4003");
        entity.setFirstName("Mei");
        entity.setLastName("Lin");
        entity.setDepartment("Pediatrics");
        entity.setDesignation("Nurse");
        entity.setStatus(EmployeeStatus.ACTIVE);

        EmployeeSummaryResponse summary = mapper.toSummary(entity);

        assertThat(summary.fullName()).isEqualTo("Mei Lin");
        assertThat(summary.department()).isEqualTo("Pediatrics");
    }
}