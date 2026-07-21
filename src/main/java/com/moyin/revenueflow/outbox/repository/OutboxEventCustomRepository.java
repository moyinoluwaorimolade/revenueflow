package com.moyin.revenueflow.outbox.repository;

import java.util.List;


import com.moyin.revenueflow.outbox.entity.OutboxEvent;

public interface OutboxEventCustomRepository {

	List<OutboxEvent> findClaimableEvents(int batchSize);
}
