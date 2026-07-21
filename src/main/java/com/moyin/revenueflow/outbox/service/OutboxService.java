package com.moyin.revenueflow.outbox.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.moyin.revenueflow.outbox.entity.OutboxEvent;
import com.moyin.revenueflow.outbox.entity.OutboxStatus;
import com.moyin.revenueflow.outbox.repository.OutboxEventRepository;

@Service
public class OutboxService {

    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;
    
    public OutboxService(OutboxEventRepository outboxRepository,
                         ObjectMapper objectMapper) {

        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;

    }

    public void saveEvent(String eventType, Object payload) {

        try {

            String jsonPayload = objectMapper.writeValueAsString(payload);
            OutboxEvent event = OutboxEvent.builder()
                    .eventType(eventType)
                    .payload(jsonPayload)
                    .status(OutboxStatus.PENDING)
                    .createdAt(LocalDateTime.now())
                    .build();

            outboxRepository.save(event);

        } catch (JsonProcessingException e) {

            throw new RuntimeException("Failed to serialize outbox event", e);

        }

    }

}