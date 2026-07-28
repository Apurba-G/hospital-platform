// src/main/java/com/hospital/crud/repository/DeadLetterLogRepository.java
package com.hospital.crud.repository;

import com.hospital.crud.entity.DeadLetterLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DeadLetterLogRepository extends JpaRepository<DeadLetterLog, UUID> {
}