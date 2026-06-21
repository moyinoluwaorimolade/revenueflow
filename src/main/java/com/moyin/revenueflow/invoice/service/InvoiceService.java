package com.moyin.revenueflow.invoice.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.moyin.revenueflow.invoice.entity.Invoice;
import com.moyin.revenueflow.invoice.entity.InvoiceStatus;
import com.moyin.revenueflow.invoice.repository.InvoiceRepository;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public Invoice generateInvoice(String customerId, BigDecimal subscriptionAmount) {

        BigDecimal vatRate = new BigDecimal("0.21");

        BigDecimal vat = subscriptionAmount
                .multiply(vatRate)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalAmount = subscriptionAmount.add(vat);

        LocalDateTime now = LocalDateTime.now();

        Invoice invoice = Invoice.builder()
                .invoiceNumber(generateInvoiceNumber())
                .customerId(customerId)
                .subscriptionAmount(subscriptionAmount)
                .vat(vat)
                .totalAmount(totalAmount)
                .status(InvoiceStatus.GENERATED)
                .dueDate(LocalDate.now().plusDays(30))
                .createdAt(now)
                .updatedAt(now)
                .build();

        return invoiceRepository.save(invoice);
    }

    private String generateInvoiceNumber() {
        return "INV-" + System.currentTimeMillis();
    }
}