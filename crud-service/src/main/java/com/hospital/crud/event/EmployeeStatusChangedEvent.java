// src/main/java/com/hospital/crud/event/EmployeeStatusChangedEvent.java
package com.hospital.crud.event;

import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package

import java.time.Instant;
import java.util.UUID;

public record EmployeeStatusChangedEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        Payload payload
) {
    public record Payload(
            UUID employeeId,
            EmployeeStatus fromStatus,
            EmployeeStatus toStatus,
            UUID changedBy
    ) {}

    public static EmployeeStatusChangedEvent of(
            UUID employeeId,
            EmployeeStatus from,
            EmployeeStatus to,
            UUID changedBy
    ) {
        return new EmployeeStatusChangedEvent(
                UUID.randomUUID().toString(),
                "employee.status-changed",
                Instant.now(),
                new Payload(employeeId, from, to, changedBy)
        );
    }
}