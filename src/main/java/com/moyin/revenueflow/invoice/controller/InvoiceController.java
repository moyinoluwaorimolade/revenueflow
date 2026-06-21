package com.moyin.revenueflow.invoice.controller;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.*;

import com.moyin.revenueflow.invoice.entity.Invoice;
import com.moyin.revenueflow.invoice.service.InvoiceService;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping("/generate")
    public Invoice generateInvoice(
            @RequestParam String customerId,
            @RequestParam BigDecimal subscriptionAmount) {

        return invoiceService.generateInvoice(customerId, subscriptionAmount);
    }
}