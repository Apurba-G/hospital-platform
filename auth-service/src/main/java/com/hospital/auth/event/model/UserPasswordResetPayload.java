package com.hospital.auth.event.model;

import java.util.UUID;

public record UserPasswordResetPayload(UUID userId) {}
