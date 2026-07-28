// src/main/java/com/hospital/crud/repository/EmployeeStatusHistoryRepository.java
package com.hospital.crud.repository;

import com.hospital.crud.entity.EmployeeStatusHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EmployeeStatusHistoryRepository extends JpaRepository<EmployeeStatusHistory, UUID> {

    Page<EmployeeStatusHistory> findByEmployeeIdOrderByChangedAtDesc(UUID employeeId, Pageable pageable);
}