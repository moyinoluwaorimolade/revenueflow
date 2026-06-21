# RevenueFlow

A billing and payment reconciliation engine built with Spring Boot.

## Problem
Payment providers may send duplicate webhook events or delayed payment confirmations.
This can cause incorrect balances and broken financial reporting.

RevenueFlow solves this using:
- Invoice generation
- Payment ingestion
- Idempotent webhook handling
- Reconciliation engine
- Audit trail

## Tech Stack
- Java 21
- Spring Boot
- PostgreSQL
- RabbitMQ
- Docker