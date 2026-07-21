package com.moyin.revenueflow.outbox.scheduler;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.moyin.revenueflow.common.dto.PaymentEventMessage;
import com.moyin.revenueflow.common.messaging.RabbitPublisher;
import com.moyin.revenueflow.outbox.entity.OutboxEvent;
import com.moyin.revenueflow.outbox.entity.OutboxStatus;
import com.moyin.revenueflow.outbox.repository.OutboxEventRepository;
import com.moyin.revenueflow.outbox.service.OutboxClaimService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisherScheduler {

	private final OutboxEventRepository outboxEventRepository;
	private final RabbitPublisher rabbitPublisher;
	private final ObjectMapper objectMapper;
	private final OutboxClaimService outboxClaimService;

	@Scheduled(fixedDelay = 10000)
	public void publishPendingEvents() {

		List<OutboxEvent> events = outboxClaimService.claimPendingEvents();
	    try {
			Thread.sleep(60_000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} // 60,000 milliseconds = 1 minute

		for (OutboxEvent event : events) {
			try {
				PaymentEventMessage message = objectMapper.readValue(event.getPayload(), PaymentEventMessage.class);

				rabbitPublisher.publishPaymentEvent(message);
				event.setStatus(OutboxStatus.PUBLISHED);
				event.setPublishedAt(LocalDateTime.now());
				event.setProcessingExpiresAt(null);
				outboxEventRepository.save(event);

				log.info("Published Outbox Event {}", event.getId());

			} catch (Exception ex) {
				event.setStatus(OutboxStatus.PENDING);
				event.setProcessingExpiresAt(null);

				outboxEventRepository.save(event);
				log.info("Event {} reset back to {}", event.getId(), event.getStatus());
				log.error("Failed to publish Outbox Event {}", event.getId(), ex);
			}
		}

	}
}