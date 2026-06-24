package com.moyin.revenueflow.invoice.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class GenerateInvoiceRequest {

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotNull(message = "Subscription amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal subscriptionAmount;

    
}