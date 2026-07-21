package com.moyin.revenueflow.outbox.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.moyin.revenueflow.outbox.entity.OutboxEvent;
import com.moyin.revenueflow.outbox.entity.OutboxStatus;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class OutboxEventCustomRepositoryImpl
        implements OutboxEventCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

	@Override
	public List<OutboxEvent> findClaimableEvents(int batchSize) {
		String sql = """
		        SELECT *
		        FROM outbox_events
		        WHERE (
		            status = :pendingStatus
		            OR (
		                status = :processingStatus
		                AND processing_expires_at <= NOW()
		            )
		        )
		        ORDER BY created_at, id
		        FOR UPDATE SKIP LOCKED
		        """;		
		
		return entityManager
				.createNativeQuery(sql, OutboxEvent.class)
				.setParameter("pendingStatus", OutboxStatus.PENDING.name())
	            .setParameter("processingStatus", OutboxStatus.PROCESSING.name())
	            .setMaxResults(batchSize)
	            .getResultList();	}

}