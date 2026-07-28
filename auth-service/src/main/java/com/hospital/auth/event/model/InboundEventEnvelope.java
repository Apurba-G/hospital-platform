package com.hospital.auth.event.model;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

/**
 * Inbound Kafka event envelope wrapping eventId, eventType, occurredAt, and JsonNode payload.
 */
public record InboundEventEnvelope(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        JsonNode payload
) {}