package com.hospital.auth.event.model;

import java.util.UUID;

/** Mirrors crud-service's `employee.onboarded` payload. */
public record EmployeeOnboardedPayload(
        UUID employeeId,
        String email,
        String suggestedRole
) {}