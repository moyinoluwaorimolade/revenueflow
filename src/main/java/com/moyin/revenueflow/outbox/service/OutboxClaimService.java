package com.moyin.revenueflow.outbox.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import com.moyin.revenueflow.outbox.component.OutboxPublisherProperties;
import com.moyin.revenueflow.outbox.entity.OutboxEvent;
import com.moyin.revenueflow.outbox.entity.OutboxStatus;
import com.moyin.revenueflow.outbox.repository.OutboxEventRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxClaimService {
	
    private final OutboxEventRepository repository;


    private final OutboxPublisherProperties properties;
    
	@Transactional
	public List<OutboxEvent> claimPendingEvents(){
		
		List<OutboxEvent> events =
		repository.findClaimableEvents(properties.getBatchSize());
        for (OutboxEvent event : events) {
            log.info("Claiming {} events: {}", events.size(),
            	    events.stream()
                    .map(OutboxEvent::getId)
                    .toList());

            event.setStatus(OutboxStatus.PROCESSING);
            event.setProcessingExpiresAt(LocalDateTime.now().plusMinutes(properties.getProcessingTimeoutMinutes()));
        }

        return repository.saveAll(events);
	}
}
