package com.moyin.revenueflow.invoice.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.moyin.revenueflow.common.exception.ResourceNotFoundException;
import com.moyin.revenueflow.invoice.dto.InvoiceResponse;
import com.moyin.revenueflow.invoice.entity.Invoice;
import com.moyin.revenueflow.invoice.entity.InvoiceStatus;
import com.moyin.revenueflow.invoice.repository.InvoiceRepository;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public InvoiceResponse generateInvoice(String customerId, BigDecimal subscriptionAmount) {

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

        Invoice savedInvoice = invoiceRepository.save(invoice);

        return InvoiceResponse.builder()
                .invoiceNumber(savedInvoice.getInvoiceNumber())
                .customerId(savedInvoice.getCustomerId())
                .subscriptionAmount(savedInvoice.getSubscriptionAmount())
                .vat(savedInvoice.getVat())
                .totalAmount(savedInvoice.getTotalAmount())
                .status(savedInvoice.getStatus().name())
                .dueDate(savedInvoice.getDueDate())
                .createdAt(savedInvoice.getCreatedAt())
                .updatedAt(savedInvoice.getUpdatedAt())
                .build();    }

    private String generateInvoiceNumber() {
        return "INV-" + System.currentTimeMillis();
    }
    
    public InvoiceResponse getInvoiceByNumber(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invoice not found: " + invoiceNumber));

        return mapToResponse(invoice);
    }
    
    public List<InvoiceResponse> getAllInvoices() {
        return invoiceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    private InvoiceResponse mapToResponse(Invoice invoice) {
        return InvoiceResponse.builder()
                .invoiceNumber(invoice.getInvoiceNumber())
                .customerId(invoice.getCustomerId())
                .subscriptionAmount(invoice.getSubscriptionAmount())
                .vat(invoice.getVat())
                .totalAmount(invoice.getTotalAmount())
                .status(invoice.getStatus().name())
                .dueDate(invoice.getDueDate())
                .createdAt(invoice.getCreatedAt())
                .updatedAt(invoice.getUpdatedAt())
                .build();
    }
    
}