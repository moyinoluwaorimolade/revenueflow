package com.moyin.revenueflow.audit.entity;

public enum AuditEventType {
    INVOICE_GENERATED,
    PAYMENT_RECEIVED,
    PAYMENT_FAILED,
    DUPLICATE_WEBHOOK_IGNORED
}