# RevenueFlow

A **fintech-grade billing and payment reconciliation engine** built with Java, Spring Boot, PostgreSQL, RabbitMQ, and Docker.

RevenueFlow simulates how real payment platforms process invoices, receive payment webhooks, prevent duplicate transaction processing, publish payment events asynchronously, and maintain audit-ready financial records.

---

## Problem Statement

Payment providers can send:

* Duplicate webhook events
* Delayed payment confirmations
* Repeated retry callbacks
* Out-of-order payment notifications

Without proper safeguards, this can cause:

* Duplicate payments being processed
* Incorrect invoice balances
* Broken financial reporting
* Audit inconsistencies

RevenueFlow solves these problems using **idempotency**, **transactional database updates**, **event-driven messaging**, and **audit trails**.

---

## Architecture Overview

```text
Client / Merchant
       │
       ▼
 Invoice API
       │
       ▼
 PostgreSQL
       │
       ▼
Payment Provider Webhook
       │
       ▼
Webhook Controller
       │
       ▼
 Idempotency Check
       │
       ▼
 Payment Service
       │
 ┌─────┴─────────────┐
 ▼                   ▼
Audit Trail     Transaction Update
       │
       ▼
 RabbitMQ Publisher
       │
       ▼
 Async Consumers (Future)
 ├── Reconciliation Service
 └── Notification Service
```

---

## Core Features

### Invoice Generation

Generate invoices for customer subscriptions with automatic VAT calculation.

### Payment Webhook Processing

Receive asynchronous payment notifications from external payment providers.

### Idempotency Protection

Prevents duplicate payment events from being processed multiple times.

### Transactional Database Updates

Ensures payment updates and audit logging occur atomically.

### Audit Trail

Stores critical financial actions for traceability and debugging.

### Event-Driven Messaging

Publishes payment events asynchronously via RabbitMQ.

### Financial Reconciliation (In Progress)

Matches invoices against provider payment records to detect inconsistencies.

---

## Tech Stack

### Backend

* Java 21
* Spring Boot
* Spring Data JPA
* Hibernate

### Database

* PostgreSQL

### Messaging

* RabbitMQ

### DevOps / Infrastructure

* Docker
* Docker Compose
* Maven

---

## Project Structure

```bash
revenueflow/
├── src/
│   ├── invoice/
│   ├── payment/
│   ├── audit/
│   ├── reconciliation/
│   └── common/
├── docs/
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

## Setup Guide

### Prerequisites

Install:

* Java 21+
* Docker Desktop
* Git
* Maven (optional, project includes Maven Wrapper)

---

### Clone Repository

```bash
git clone https://github.com/moyinoluwaorimolade/revenueflow.git
cd revenueflow
```

---

### Start Infrastructure

Start PostgreSQL and RabbitMQ using Docker:

```bash
docker compose up -d
```

This starts:

### PostgreSQL

* Host: localhost
* Port: 5432
* Database: revenueflow
* Username: admin
* Password: admin

### RabbitMQ

* Host: localhost
* AMQP Port: 5672
* Management UI Port: 15672
* Username: guest
* Password: guest

RabbitMQ Management UI:

http://localhost:15672

---

### Run Application

Using Maven Wrapper:

```bash
./mvnw spring-boot:run
```

Windows:

```bash
mvnw.cmd spring-boot:run
```

Application runs on:

```text
http://localhost:8080
```

---

## Configuration

Application configuration:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/revenueflow
    username: admin
    password: admin

  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

server:
  port: 8080
```

---

# API Documentation

---

## 1. Generate Invoice

Creates a new customer invoice and computes VAT automatically.

### Endpoint

```http
POST /api/invoices/generate
```

### Request

```http
http://localhost:8080/api/invoices/generate?customerId=CUST001&subscriptionAmount=100
```

### Sample Response

```json
{
  "id": 1,
  "invoiceNumber": "INV-1750348391231",
  "customerId": "CUST001",
  "subscriptionAmount": 100,
  "vat": 21.00,
  "totalAmount": 121.00,
  "status": "GENERATED"
}
```

### Business Logic

* Generates unique invoice number
* Calculates VAT at 21%
* Computes total amount
* Persists invoice in PostgreSQL
* Sets status to `GENERATED`

---

## 2. Payment Webhook

Receives payment event from external payment provider.

### Endpoint

```http
POST /api/payments/webhook
```

### Request Body

```json
{
  "transactionId": "TX123",
  "invoiceNumber": "YOUR_REAL_INVOICE_NUMBER",
  "status": "SUCCESS"
}
```

### Expected Response

```text
Webhook processed successfully
```

### Processing Flow

* Validates webhook payload
* Performs idempotency check
* Updates payment status
* Writes audit record
* Publishes payment event to RabbitMQ

---

## Screenshots

Recommended screenshots to add:

* Postman invoice generation response
* Successful webhook processing
* RabbitMQ queue containing payment event
* PostgreSQL records after payment update

Add screenshots inside `/docs/screenshots`.

Example:

```markdown
![Invoice API](docs/screenshots/invoice-api.png)
![RabbitMQ Queue](docs/screenshots/rabbitmq.png)
```

---

## Roadmap

Planned improvements:

* Transactional Outbox Pattern
* Retry Policies
* Dead Letter Queues
* Payment Reconciliation Scheduler
* Provider API Simulation
* Notification Service
* Metrics & Monitoring
* Integration Testing

---

## Learning Goals

This project is designed to deepen practical knowledge in:

* Payment systems engineering
* Distributed systems
* Event-driven architecture
* Reliability engineering
* Financial reconciliation
* Scalable backend design
