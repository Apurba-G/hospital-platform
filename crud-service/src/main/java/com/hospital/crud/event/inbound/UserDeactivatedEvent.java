// src/main/java/com/hospital/crud/event/inbound/UserDeactivatedEvent.java
package com.hospital.crud.event.inbound;

import java.time.Instant;

public record UserDeactivatedEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        Payload payload
) {
    public record Payload(
            String userId,
            String reason
    ) {}
}