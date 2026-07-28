// src/main/java/com/hospital/crud/dto/response/EmployeeStatusHistoryResponse.java
package com.hospital.crud.dto.response;

import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import com.hospital.crud.entity.EmployeeStatusHistory;

import java.time.Instant;
import java.util.UUID;

public record EmployeeStatusHistoryResponse(
        UUID id,
        EmployeeStatus fromStatus,
        EmployeeStatus toStatus,
        String reason,
        UUID changedBy,
        Instant changedAt
) {
    public static EmployeeStatusHistoryResponse from(EmployeeStatusHistory h) {
        return new EmployeeStatusHistoryResponse(
                h.getId(),
                h.getFromStatus(),
                h.getToStatus(),
                h.getReason(),
                h.getChangedBy(),
                h.getChangedAt()
        );
    }
}