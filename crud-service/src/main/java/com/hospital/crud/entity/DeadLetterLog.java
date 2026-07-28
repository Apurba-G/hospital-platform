// src/main/java/com/hospital/crud/entity/DeadLetterLog.java
package com.hospital.crud.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "dead_letter_log")
@SuppressWarnings({
        "unused",
        "JpaAttributeTypeInspection",
        "JpaDataSourceORMInspection"
})
public class DeadLetterLog {

    @Id
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "event_id", nullable = false, length = 100)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt;

    protected DeadLetterLog() {
        // Required by JPA specification
    }

    public DeadLetterLog(String eventId, String eventType, String payload, String errorMessage) {
        this.eventId      = eventId;
        this.eventType    = eventType;
        this.payload      = payload;
        this.errorMessage = errorMessage;
        this.receivedAt   = Instant.now();
    }

    public UUID getId()             { return id; }
    public String getEventId()      { return eventId; }
    public String getEventType()    { return eventType; }
    public String getPayload()      { return payload; }
    public String getErrorMessage() { return errorMessage; }
    public Instant getReceivedAt()  { return receivedAt; }
}