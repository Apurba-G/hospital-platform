package com.hospital.auth.service;

import com.hospital.auth.event.model.InboundEventEnvelope;

public interface DeadLetterAuditService {

    void record(InboundEventEnvelope envelope, String reason);

    void record(Object payload, String reason);
}