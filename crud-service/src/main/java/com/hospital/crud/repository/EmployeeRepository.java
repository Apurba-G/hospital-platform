// src/main/java/com/hospital/crud/repository/EmployeeRepository.java
package com.hospital.crud.repository;

import com.hospital.crud.entity.Employee;
import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByEmployeeCode(String employeeCode);

    Optional<Employee> findByEmail(String email);

    Optional<Employee> findByAuthUserId(UUID authUserId);

    boolean existsByEmail(String email);

    boolean existsByEmployeeCode(String employeeCode);

    Page<Employee> findByStatus(EmployeeStatus status, Pageable pageable);

    @Query("""
        SELECT e FROM Employee e
        WHERE (:department IS NULL OR e.department = :department)
          AND (:status     IS NULL OR e.status     = :status)
    """)
    Page<Employee> findByFilters(
            @Param("department") String department,
            @Param("status")     EmployeeStatus status,
            Pageable pageable
    );
}