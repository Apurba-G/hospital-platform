package com.hospital.auth.event.model;

import java.util.UUID;

public record UserAccountCreationFailedPayload(UUID employeeId, String reason) {}
