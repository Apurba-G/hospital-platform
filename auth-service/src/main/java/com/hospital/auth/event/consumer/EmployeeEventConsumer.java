package com.hospital.auth.event.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.auth.entity.ProcessedEvent;
import com.hospital.auth.entity.User;
import com.hospital.auth.event.model.EmployeeOnboardedPayload;
import com.hospital.auth.event.model.InboundEventEnvelope;
import com.hospital.auth.event.publisher.UserEventPublisher;
import com.hospital.auth.exception.DuplicateResourceException;
import com.hospital.auth.repository.ProcessedEventRepository;
import com.hospital.auth.service.DeadLetterAuditService;
import com.hospital.auth.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consumes the `employee-events` topic (crud-service -> auth-service leg of the onboarding saga).
 * Section 1.3 of v3 Architecture Spec: Implements @RetryableTopic (4 attempts, exponential backoff)
 * and @DltHandler audit recording for non-blocking retry & DLT pattern.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EmployeeEventConsumer {

    private final ProcessedEventRepository processedEventRepository;
    private final UserService userService;
    private final UserEventPublisher userEventPublisher;
    private final DeadLetterAuditService deadLetterAuditService;
    private final ObjectMapper objectMapper;

    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 1000, multiplier = 3),
            dltTopicSuffix = "-dlt",
            autoCreateTopics = "true",
            dltStrategy = DltStrategy.FAIL_ON_ERROR
    )
    @KafkaListener(
            topics = "${app.kafka.topics.employee-events:employee-events}",
            groupId = "auth-service",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void onEmployeeEvent(InboundEventEnvelope envelope) {
        if (envelope == null || envelope.eventId() == null) {
            log.warn("Received empty or null Kafka event envelope");
            return;
        }

        if (processedEventRepository.existsById(envelope.eventId())) {
            log.debug("Skipping already-processed event {} ({})", envelope.eventId(), envelope.eventType());
            return;
        }

        if ("employee.onboarded".equals(envelope.eventType())) {
            handleEmployeeOnboarded(envelope);
        } else {
            log.debug("Ignoring event type '{}' on employee-events (no action defined for auth-service)", envelope.eventType());
        }

        processedEventRepository.save(ProcessedEvent.builder()
                .eventId(envelope.eventId())
                .eventType(envelope.eventType())
                .build());
    }

    @DltHandler
    public void onDeadLetter(
            InboundEventEnvelope envelope,
            @Header(value = KafkaHeaders.EXCEPTION_MESSAGE, required = false) String exMsg
    ) {
        log.error("Employee event {} failed all retries. Routing to DLT: {}", envelope != null ? envelope.eventId() : "null", exMsg);
        deadLetterAuditService.record(envelope, exMsg != null ? exMsg : "Max retry attempts exhausted");
    }

    private void handleEmployeeOnboarded(InboundEventEnvelope envelope) {
        EmployeeOnboardedPayload payload = objectMapper.convertValue(envelope.payload(), EmployeeOnboardedPayload.class);
        try {
            User created = userService.createPendingUserFromOnboarding(payload);
            userEventPublisher.publishUserAccountCreated(payload.employeeId(), created.getId());
            log.info("Created pending user {} for onboarded employee {}", created.getId(), payload.employeeId());
        } catch (DuplicateResourceException e) {
            log.warn("Onboarding failed for employeeId={}: {}", payload.employeeId(), e.getMessage());
            userEventPublisher.publishUserAccountCreationFailed(payload.employeeId(), e.getMessage());
        }
    }
}