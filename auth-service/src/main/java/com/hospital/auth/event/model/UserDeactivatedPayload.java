package com.hospital.auth.event.model;

import java.util.UUID;

public record UserDeactivatedPayload(UUID userId, String reason) {}
