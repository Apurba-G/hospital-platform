package com.hospital.auth.event.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Outbound Kafka event envelope wrapping eventId, eventType, occurredAt, and typed payload.
 */
public record OutboundEvent<T>(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        T payload
) {
    public static <T> OutboundEvent<T> of(String eventType, T payload) {
        return new OutboundEvent<>(UUID.randomUUID(), eventType, Instant.now(), payload);
    }
}