package com.moyin.revenueflow.outbox.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.moyin.revenueflow.outbox.entity.OutboxEvent;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long>,OutboxEventCustomRepository {

	

}