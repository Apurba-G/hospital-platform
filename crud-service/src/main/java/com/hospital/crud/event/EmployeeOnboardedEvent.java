// src/main/java/com/hospital/crud/event/EmployeeOnboardedEvent.java
package com.hospital.crud.event;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

public record EmployeeOnboardedEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        Payload payload
) {
    public record Payload(
            UUID employeeId,
            String email,
            String suggestedRole
    ) {}

    public static EmployeeOnboardedEvent of(UUID employeeId, String email, String designation) {
        return new EmployeeOnboardedEvent(
                UUID.randomUUID().toString(),
                "employee.onboarded",
                Instant.now(),
                new Payload(employeeId, email, resolveRole(designation))
        );
    }

    private static String resolveRole(String designation) {
        if (designation == null) return "STAFF";
        return switch (designation.toUpperCase(Locale.ROOT)) {
            case "DOCTOR", "CONSULTANT", "SURGEON" -> "DOCTOR";
            case "NURSE", "SENIOR NURSE"            -> "NURSE";
            case "ADMIN", "HR"                      -> "ADMIN";
            default                                 -> "STAFF";
        };
    }
}