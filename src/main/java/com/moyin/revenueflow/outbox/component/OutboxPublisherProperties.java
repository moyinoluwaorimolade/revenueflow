package com.moyin.revenueflow.outbox.component;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@ConfigurationProperties(prefix = "outbox.publisher")
@Component
@Getter
@Setter
public class OutboxPublisherProperties {
	private int batchSize = 100;
	private int processingTimeoutMinutes = 5;
}
