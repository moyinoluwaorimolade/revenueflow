package com.moyin.revenueflow.outbox.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.moyin.revenueflow.outbox.entity.OutboxEvent;
import com.moyin.revenueflow.outbox.entity.OutboxStatus;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long>,OutboxEventCustomRepository {

	

}