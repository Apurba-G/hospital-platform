package com.hospital.auth.repository;

import com.hospital.auth.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Repository for Kafka idempotency guard ledger (v3 Fix #1).
 */
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, UUID> {
}