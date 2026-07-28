// src/main/java/com/hospital/crud/event/EmployeeEventPublisher.java
package com.hospital.crud.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class EmployeeEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EmployeeEventPublisher.class);
    private static final String TOPIC = "employee-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public EmployeeEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(EmployeeOnboardedEvent event) {
        send(event.payload().employeeId().toString(), event, event.eventId());
    }

    public void publish(EmployeeStatusChangedEvent event) {
        send(event.payload().employeeId().toString(), event, event.eventId());
    }

    private void send(String key, Object event, String eventId) {
        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(TOPIC, key, event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("[Kafka] Failed to publish event {} (eventId={}): {}",
                        event.getClass().getSimpleName(), eventId, ex.getMessage(), ex);
            } else {
                log.debug("[Kafka] Published event {} (eventId={}) → partition {} offset {}",
                        event.getClass().getSimpleName(),
                        eventId,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}