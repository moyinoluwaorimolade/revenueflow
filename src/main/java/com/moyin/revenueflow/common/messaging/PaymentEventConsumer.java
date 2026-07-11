package com.moyin.revenueflow.common.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.moyin.revenueflow.common.dto.PaymentEventMessage;
import com.moyin.revenueflow.config.RabbitConfig;

@Component
public class PaymentEventConsumer {
	
	private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);
	@RabbitListener(queues = RabbitConfig.PAYMENT_QUEUE)
	public void consumePaymentEvent(PaymentEventMessage message) {
		
		System.out.println("=================================");
        System.out.println("PAYMENT EVENT RECEIVED");
        System.out.println("Event Type: " + message.getEventType());
        System.out.println("Transaction ID: " + message.getTransactionId());
        System.out.println("Invoice Number: " + message.getInvoiceNumber());
        System.out.println("Simulating receipt generation...");
        System.out.println("=================================");
	}

}
