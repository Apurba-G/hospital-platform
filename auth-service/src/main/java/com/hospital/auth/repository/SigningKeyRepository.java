package com.hospital.auth.repository;

import com.hospital.auth.entity.SigningKey;
import com.hospital.auth.enums.SigningKeyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SigningKeyRepository extends JpaRepository<SigningKey, String> {

    Optional<SigningKey> findByStatus(SigningKeyStatus status);

    List<SigningKey> findByStatusOrRetiredAtAfter(SigningKeyStatus status, Instant retiredAfter);
}