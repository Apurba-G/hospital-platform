// src/main/java/com/hospital/crud/repository/EmployeeDocumentRepository.java
package com.hospital.crud.repository;

import com.hospital.crud.entity.EmployeeDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeDocumentRepository extends JpaRepository<EmployeeDocument, UUID> {

    List<EmployeeDocument> findByEmployeeId(UUID employeeId);

    Optional<EmployeeDocument> findByEmployeeIdAndDocumentType(UUID employeeId, String documentType);

    boolean existsByEmployeeIdAndDocumentType(UUID employeeId, String documentType);

    boolean existsByEmployeeIdAndVerifiedTrue(UUID employeeId);

    @Query("""
        SELECT d FROM EmployeeDocument d
        WHERE d.expiryDate IS NOT NULL
          AND d.expiryDate <= :to
        ORDER BY d.expiryDate ASC
    """)
    List<EmployeeDocument> findExpiringSoon(@Param("to") LocalDate to);
}