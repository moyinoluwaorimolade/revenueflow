package com.moyin.revenueflow.audit.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.moyin.revenueflow.audit.entity.AuditEvent;
import com.moyin.revenueflow.audit.entity.AuditEventType;
import com.moyin.revenueflow.audit.repository.AuditEventRepository;

@Service
public class AuditService {

    private final AuditEventRepository auditEventRepository;

    public AuditService(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    public void logEvent(AuditEventType eventType, String payload) {

        AuditEvent event = AuditEvent.builder()
                .eventType(eventType)
                .payload(payload)
                .createdAt(LocalDateTime.now())
                .build();

        auditEventRepository.save(event);
    }
}