package com.hospital.auth.service.impl;

import com.hospital.auth.event.model.InboundEventEnvelope;
import com.hospital.auth.service.DeadLetterAuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeadLetterAuditServiceImpl implements DeadLetterAuditService {

    @Override
    public void record(InboundEventEnvelope envelope, String reason) {
        if (envelope != null) {
            log.error("Audit DLT Event [eventId={}, eventType={}]: {}", envelope.eventId(), envelope.eventType(), reason);
        } else {
            log.error("Audit DLT Event [envelope=null]: {}", reason);
        }
    }

    @Override
    public void record(Object payload, String reason) {
        log.error("Audit DLT Event [payload={}]: {}", payload, reason);
    }
}