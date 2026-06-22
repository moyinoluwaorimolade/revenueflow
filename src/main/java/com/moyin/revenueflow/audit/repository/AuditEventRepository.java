package com.moyin.revenueflow.audit.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.moyin.revenueflow.audit.entity.AuditEvent;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {
}