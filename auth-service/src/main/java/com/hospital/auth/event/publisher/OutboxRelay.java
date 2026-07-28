package com.hospital.auth.event.publisher;

import com.hospital.auth.entity.OutboxEvent;
import com.hospital.auth.enums.OutboxStatus;
import com.hospital.auth.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Relays outbox rows to Kafka. Runs on a short fixed delay to ensure reliable event dispatch
 * without losing saga messages during crashes.
 */
@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class OutboxRelay {

    private static final int BATCH_SIZE = 100;
    private static final int MAX_RETRIES_BEFORE_ALERT = 10;

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> stringKafkaTemplate;

    @Value("${app.kafka.topics.user-events:user-events}")
    private String userEventsTopic;

    @Scheduled(fixedDelayString = "2000")
    @Transactional
    public void relay() {
        List<OutboxEvent> batch = outboxEventRepository.lockNextBatch(OutboxStatus.PENDING, PageRequest.of(0, BATCH_SIZE));
        if (batch.isEmpty()) {
            return;
        }

        for (OutboxEvent event : batch) {
            try {
                stringKafkaTemplate.send(userEventsTopic, event.getAggregateId().toString(), event.getPayload()).get();
                event.setStatus(OutboxStatus.PUBLISHED);
                event.setPublishedAt(Instant.now());
            } catch (Exception e) {
                event.setRetryCount(event.getRetryCount() + 1);
                log.warn("Outbox relay failed for eventId={} type={} (attempt {}): {}",
                        event.getId(), event.getEventType(), event.getRetryCount(), e.getMessage());
                if (event.getRetryCount() >= MAX_RETRIES_BEFORE_ALERT) {
                    log.error("Outbox event {} has failed {} times - investigate Kafka connectivity",
                            event.getId(), event.getRetryCount());
                }
            }
            outboxEventRepository.save(event);
        }
    }
}