// src/main/java/com/hospital/crud/event/inbound/UserAccountCreatedEvent.java
package com.hospital.crud.event.inbound;

import java.time.Instant;

public record UserAccountCreatedEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        Payload payload
) {
    public record Payload(
            String userId,       // auth-service user UUID
            String employeeId,   // echoed back so crud-service can match the record
            String email
    ) {}
}