package com.hospital.auth.event.model;

import java.util.UUID;

public record UserAccountCreatedPayload(UUID employeeId, UUID userId) {}