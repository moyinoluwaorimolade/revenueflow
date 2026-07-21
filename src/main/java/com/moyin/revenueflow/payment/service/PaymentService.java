package com.moyin.revenueflow.payment.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.moyin.revenueflow.audit.entity.AuditEventType;
import com.moyin.revenueflow.audit.service.AuditService;
import com.moyin.revenueflow.common.dto.ApiResponse;
import com.moyin.revenueflow.common.dto.PaymentEventMessage;
import com.moyin.revenueflow.common.exception.ResourceNotFoundException;
import com.moyin.revenueflow.common.messaging.RabbitPublisher;
import com.moyin.revenueflow.invoice.entity.Invoice;
import com.moyin.revenueflow.invoice.entity.InvoiceStatus;
import com.moyin.revenueflow.invoice.repository.InvoiceRepository;
import com.moyin.revenueflow.outbox.service.OutboxService;
import com.moyin.revenueflow.payment.dto.PaymentWebhookRequest;
import com.moyin.revenueflow.payment.entity.Payment;
import com.moyin.revenueflow.payment.entity.PaymentStatus;
import com.moyin.revenueflow.payment.repository.PaymentRepository;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final InvoiceRepository invoiceRepository;
	private final AuditService auditService;
	private final RabbitPublisher rabbitPublisher;
	private final OutboxService outboxService;

	public PaymentService(PaymentRepository paymentRepository, InvoiceRepository invoiceRepository,
			AuditService auditService, RabbitPublisher rabbitPublisher, OutboxService outboxService) {
		this.paymentRepository = paymentRepository;
		this.invoiceRepository = invoiceRepository;
		this.auditService = auditService;
		this.rabbitPublisher = rabbitPublisher;
		this.outboxService = outboxService;
	}

	@Transactional
	public ApiResponse<String> processWebhook(PaymentWebhookRequest request) {

		//Idempotency check
		if (paymentRepository.findByTransactionId(request.getTransactionId()).isPresent()) {
			auditService.logEvent(AuditEventType.DUPLICATE_WEBHOOK_IGNORED,
					"Duplicate transactionId: " + request.getTransactionId());
			ApiResponse<String> apiResponse = ApiResponse.<String>builder().success(true).message("Duplicate webhook ignored").data(request.getTransactionId()).build();
			return apiResponse;
		}

		//Invoice-existence check
		Invoice invoice = invoiceRepository.findByInvoiceNumber(request.getInvoiceNumber())
				.orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + request.getInvoiceNumber()));

		Payment payment = Payment.builder().transactionId(request.getTransactionId())
				.invoiceNumber(request.getInvoiceNumber()).amount(invoice.getTotalAmount())
				.status(PaymentStatus.valueOf(request.getStatus().toUpperCase())).processedAt(LocalDateTime.now())
				.build();
		AuditEventType eventType = payment.getStatus() == PaymentStatus.SUCCESS ? AuditEventType.PAYMENT_RECEIVED
				: AuditEventType.PAYMENT_FAILED;
		auditService.logEvent(eventType,
				"transactionId=" + payment.getTransactionId() + ", invoiceNumber=" + payment.getInvoiceNumber());

		PaymentEventMessage message = PaymentEventMessage.builder().eventType(eventType.name())
				.transactionId(payment.getTransactionId()).invoiceNumber(payment.getInvoiceNumber()).build();

		
		outboxService.saveEvent(eventType.name(), message);
		paymentRepository.save(payment);

		if (payment.getStatus() == PaymentStatus.SUCCESS) {
			invoice.setStatus(InvoiceStatus.PAID);
			invoiceRepository.save(invoice);
		}

		ApiResponse<String> apiResponse = ApiResponse.<String>builder().success(true).message("Webhook processed successfully").data(request.getTransactionId()).build();
		return apiResponse;
	}
}