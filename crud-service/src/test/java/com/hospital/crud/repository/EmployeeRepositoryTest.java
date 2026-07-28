// src/test/java/com/hospital/crud/repository/EmployeeRepositoryTest.java
package com.hospital.crud.repository;

import com.hospital.crud.entity.Employee;
import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class EmployeeRepositoryTest {

    @Autowired private TestEntityManager entityManager;
    @Autowired private EmployeeRepository employeeRepository;

    private Employee active;
    private Employee onLeave;

    @BeforeEach
    void setUp() {
        active = newEmployee("EMP-3001", "Alice", "Ng", "alice.ng@hospital.org", "Cardiology", EmployeeStatus.ACTIVE);
        onLeave = newEmployee("EMP-3002", "Ben", "Ho", "ben.ho@hospital.org", "Cardiology", EmployeeStatus.ON_LEAVE);
        entityManager.persist(active);
        entityManager.persist(onLeave);
        entityManager.flush();
    }

    @Test
    void findsByEmployeeCode() {
        Optional<Employee> found = employeeRepository.findByEmployeeCode("EMP-3001");
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("alice.ng@hospital.org");
    }

    @Test
    void findsByEmail() {
        Optional<Employee> found = employeeRepository.findByEmail("ben.ho@hospital.org");
        assertThat(found).isPresent();
        assertThat(found.get().getEmployeeCode()).isEqualTo("EMP-3002");
    }

    @Test
    void existsByEmailIsTrueForExisting() {
        assertThat(employeeRepository.existsByEmail("alice.ng@hospital.org")).isTrue();
        assertThat(employeeRepository.existsByEmail("nobody@hospital.org")).isFalse();
    }

    @Test
    void existsByEmployeeCodeIsTrueForExisting() {
        assertThat(employeeRepository.existsByEmployeeCode("EMP-3001")).isTrue();
        assertThat(employeeRepository.existsByEmployeeCode("EMP-9999")).isFalse();
    }

    @Test
    void findsByStatusPaginated() {
        Page<Employee> page = employeeRepository.findByStatus(EmployeeStatus.ACTIVE, PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getEmployeeCode()).isEqualTo("EMP-3001");
    }

    @Test
    void findsByFiltersCombiningDepartmentAndStatus() {
        Page<Employee> page = employeeRepository.findByFilters(
                "Cardiology", EmployeeStatus.ON_LEAVE, PageRequest.of(0, 10)
        );
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getEmployeeCode()).isEqualTo("EMP-3002");
    }

    @Test
    void findsByFiltersWithNullsReturnsAll() {
        Page<Employee> page = employeeRepository.findByFilters(null, null, PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    void uniqueConstraintOnEmailIsEnforced() {
        Employee duplicate = newEmployee(
                "EMP-3003", "Carl", "Wu", "alice.ng@hospital.org", "Radiology", EmployeeStatus.ACTIVE
        );
        entityManager.persist(duplicate);

        org.junit.jupiter.api.Assertions.assertThrows(
                Exception.class,
                () -> entityManager.flush()
        );
    }

    private Employee newEmployee(
            String code, String first, String last, String email, String dept, EmployeeStatus status
    ) {
        Employee e = new Employee();
        e.setEmployeeCode(code);
        e.setFirstName(first);
        e.setLastName(last);
        e.setEmail(email);
        e.setDepartment(dept);
        e.setDesignation("Staff");
        e.setStatus(status);
        e.setCreatedBy(UUID.randomUUID());
        e.setUpdatedBy(UUID.randomUUID());
        return e;
    }
}