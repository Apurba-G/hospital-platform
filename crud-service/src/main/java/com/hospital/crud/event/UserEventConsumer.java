// src/main/java/com/hospital/crud/event/UserEventConsumer.java
package com.hospital.crud.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.crud.entity.DeadLetterLog;
import com.hospital.crud.entity.EmployeeStatusHistory;
import com.hospital.crud.entity.ProcessedEvent;
import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import com.hospital.crud.event.inbound.UserAccountCreatedEvent;
import com.hospital.crud.event.inbound.UserDeactivatedEvent;
import com.hospital.crud.repository.DeadLetterLogRepository;
import com.hospital.crud.repository.EmployeeRepository;
import com.hospital.crud.repository.EmployeeStatusHistoryRepository;
import com.hospital.crud.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Component
public class UserEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserEventConsumer.class);
    private static final UUID SYSTEM_ACTOR = UUID.fromString("00000000-0000-0000-0000-000000000000");

    private final EmployeeRepository              employeeRepository;
    private final EmployeeStatusHistoryRepository historyRepository;
    private final ProcessedEventRepository        processedEventRepository;
    private final DeadLetterLogRepository         deadLetterLogRepository;
    private final ObjectMapper                    objectMapper;

    public UserEventConsumer(
            EmployeeRepository employeeRepository,
            EmployeeStatusHistoryRepository historyRepository,
            ProcessedEventRepository processedEventRepository,
            DeadLetterLogRepository deadLetterLogRepository,
            ObjectMapper objectMapper
    ) {
        this.employeeRepository       = employeeRepository;
        this.historyRepository        = historyRepository;
        this.processedEventRepository = processedEventRepository;
        this.deadLetterLogRepository  = deadLetterLogRepository;
        this.objectMapper             = objectMapper;
    }

    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 1000, multiplier = 3.0),
            dltTopicSuffix = "-dlt",
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
            autoCreateTopics = "true"
    )
    @KafkaListener(
            topics   = "user-events",
            groupId  = "${spring.kafka.consumer.group-id:crud-service}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void onUserEvent(
            @Payload Object rawPayload,
            Acknowledgment ack
    ) {
        String eventType = extractEventType(rawPayload);

        if (eventType == null) {
            log.warn("[Kafka] Received user-events message with no resolvable eventType field — skipping");
            if (ack != null) ack.acknowledge();
            return;
        }

        try {
            switch (eventType) {
                case "user.deactivated"     -> handleDeactivated(toEvent(rawPayload, UserDeactivatedEvent.class));
                case "user.account-created" -> handleAccountCreated(toEvent(rawPayload, UserAccountCreatedEvent.class));
                default -> log.debug("[Kafka] Unhandled eventType '{}' on user-events — ignoring", eventType);
            }
            if (ack != null) ack.acknowledge();
        } catch (Exception ex) {
            log.error("[Kafka] Failed to process user event (type={}): {}", eventType, ex.getMessage(), ex);
            throw ex; // Re-throw to trigger @RetryableTopic & backoff policy
        }
    }

    @DltHandler
    @Transactional
    public void onDeadLetter(
            @Payload Object rawPayload,
            @Header(value = KafkaHeaders.EXCEPTION_MESSAGE, required = false) String exMsg
    ) {
        String eventType = extractEventType(rawPayload);
        String eventId = extractEventId(rawPayload);
        String payloadJson;
        try {
            payloadJson = objectMapper.writeValueAsString(rawPayload);
        } catch (Exception e) {
            payloadJson = String.valueOf(rawPayload);
        }

        log.error("[Kafka DLT] Event exhausted retries (eventId={}, eventType={}): {}", eventId, eventType, exMsg);

        DeadLetterLog dltRecord = new DeadLetterLog(
                eventId != null ? eventId : UUID.randomUUID().toString(),
                eventType != null ? eventType : "UNKNOWN",
                payloadJson,
                exMsg != null ? exMsg : "Unknown error during event processing"
        );
        deadLetterLogRepository.save(dltRecord);
    }

    private void handleDeactivated(UserDeactivatedEvent event) {
        if (alreadyProcessed(event.eventId(), event.eventType())) return;

        UUID authUserId = UUID.fromString(event.payload().userId());

        employeeRepository.findByAuthUserId(authUserId).ifPresentOrElse(employee -> {

            EmployeeStatus from = employee.getStatus();

            if (from == EmployeeStatus.TERMINATED || from == EmployeeStatus.INACTIVE) {
                log.info("[Saga] Employee {} already in status {} — no action needed", employee.getId(), from);
                markProcessed(event.eventId(), event.eventType());
                return;
            }

            historyRepository.save(EmployeeStatusHistory.record(
                    employee,
                    from,
                    EmployeeStatus.INACTIVE,
                    "AUTH_ACCOUNT_DEACTIVATED: " + event.payload().reason(),
                    SYSTEM_ACTOR
            ));

            employee.setStatus(EmployeeStatus.INACTIVE);
            employee.setUpdatedBy(SYSTEM_ACTOR);
            employeeRepository.save(employee);

            markProcessed(event.eventId(), event.eventType());
            log.info("[Saga] Employee {} locked → INACTIVE (triggered by user.deactivated)", employee.getId());

        }, () -> log.warn("[Saga] user.deactivated received for unknown authUserId {} — no matching employee", authUserId));
    }

    private void handleAccountCreated(UserAccountCreatedEvent event) {
        if (alreadyProcessed(event.eventId(), event.eventType())) return;

        UUID employeeId = UUID.fromString(event.payload().employeeId());
        UUID authUserId = UUID.fromString(event.payload().userId());

        employeeRepository.findById(employeeId).ifPresentOrElse(employee -> {

            EmployeeStatus from = employee.getStatus();

            if (from != EmployeeStatus.PENDING_ACCOUNT) {
                log.warn("[Saga] user.account-created for employee {} but status is {} — skipping", employeeId, from);
                markProcessed(event.eventId(), event.eventType());
                return;
            }

            historyRepository.save(EmployeeStatusHistory.record(
                    employee,
                    from,
                    EmployeeStatus.ACTIVE,
                    "AUTH_ACCOUNT_CREATED",
                    SYSTEM_ACTOR
            ));

            employee.setAuthUserId(authUserId);
            employee.setStatus(EmployeeStatus.ACTIVE);
            employee.setUpdatedBy(SYSTEM_ACTOR);
            employeeRepository.save(employee);

            markProcessed(event.eventId(), event.eventType());
            log.info("[Saga] Employee {} activated → ACTIVE, linked to authUserId {}", employeeId, authUserId);

        }, () -> log.warn("[Saga] user.account-created received for unknown employeeId {}", employeeId));
    }

    private boolean alreadyProcessed(String eventId, String eventType) {
        if (processedEventRepository.existsByEventId(eventId)) {
            log.info("[Kafka] Duplicate event detected (eventId={}, type={}) — skipping", eventId, eventType);
            return true;
        }
        return false;
    }

    private void markProcessed(String eventId, String eventType) {
        processedEventRepository.save(new ProcessedEvent(eventId, eventType));
    }

    private <T> T toEvent(Object raw, Class<T> type) {
        return objectMapper.convertValue(raw, type);
    }

    private String extractEventType(Object rawPayload) {
        if (rawPayload instanceof Map<?, ?> map) {
            Object type = map.get("eventType");
            return type != null ? type.toString() : null;
        }
        return null;
    }

    private String extractEventId(Object rawPayload) {
        if (rawPayload instanceof Map<?, ?> map) {
            Object id = map.get("eventId");
            return id != null ? id.toString() : null;
        }
        return null;
    }
}