package com.hospital.auth.event.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.auth.entity.OutboxEvent;
import com.hospital.auth.event.model.OutboundEvent;
import com.hospital.auth.event.model.UserAccountCreatedPayload;
import com.hospital.auth.event.model.UserAccountCreationFailedPayload;
import com.hospital.auth.event.model.UserDeactivatedPayload;
import com.hospital.auth.event.model.UserPasswordResetPayload;
import com.hospital.auth.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Writes outbound events into the transactional outbox rather than calling Kafka directly.
 * Ensures local database changes and outbox event creation commit atomically in one transaction.
 */
@Component
@RequiredArgsConstructor
public class UserEventPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public void publishUserDeactivated(UUID userId, String reason) {
        enqueue(userId, "user.deactivated", new UserDeactivatedPayload(userId, reason));
    }

    public void publishPasswordReset(UUID userId) {
        enqueue(userId, "user.password-reset", new UserPasswordResetPayload(userId));
    }

    public void publishUserAccountCreated(UUID employeeId, UUID userId) {
        enqueue(userId, "user.account-created", new UserAccountCreatedPayload(employeeId, userId));
    }

    public void publishUserAccountCreationFailed(UUID employeeId, String reason) {
        enqueue(employeeId, "user.account-creation-failed", new UserAccountCreationFailedPayload(employeeId, reason));
    }

    private void enqueue(UUID aggregateId, String eventType, Object payload) {
        OutboundEvent<Object> event = OutboundEvent.of(eventType, payload);
        String json;
        try {
            json = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize outbound event " + eventType, e);
        }

        outboxEventRepository.save(OutboxEvent.builder()
                .id(event.eventId())
                .aggregateId(aggregateId)
                .eventType(eventType)
                .payload(json)
                .build());
    }
}