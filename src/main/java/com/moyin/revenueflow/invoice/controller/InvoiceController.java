package com.moyin.revenueflow.invoice.controller;


import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.moyin.revenueflow.common.dto.ApiResponse;
import com.moyin.revenueflow.invoice.dto.GenerateInvoiceRequest;
import com.moyin.revenueflow.invoice.dto.InvoiceResponse;
import com.moyin.revenueflow.invoice.service.InvoiceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<InvoiceResponse>> generateInvoice(
    		@Valid @RequestBody GenerateInvoiceRequest request) {

    	 InvoiceResponse response = invoiceService.generateInvoice(request.getCustomerId(),
                request.getSubscriptionAmount());
    	 
    	 ApiResponse<InvoiceResponse> apiResponse = ApiResponse.<InvoiceResponse>builder()
                 .success(true)
                 .message("Invoice generated successfully")
                 .data(response)
                 .build();
         return ResponseEntity.ok(apiResponse);

    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getAllInvoices() {

        List<InvoiceResponse> invoices = invoiceService.getAllInvoices();

        ApiResponse<List<InvoiceResponse>> response =
                ApiResponse.<List<InvoiceResponse>>builder()
                        .success(true)
                        .message("Invoices retrieved successfully")
                        .data(invoices)
                        .build();

        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{invoiceNumber}")
    public ResponseEntity<ApiResponse<InvoiceResponse>> getInvoiceByNumber(
            @PathVariable String invoiceNumber) {

        InvoiceResponse invoice = invoiceService.getInvoiceByNumber(invoiceNumber);

        ApiResponse<InvoiceResponse> response =
                ApiResponse.<InvoiceResponse>builder()
                        .success(true)
                        .message("Invoice retrieved successfully")
                        .data(invoice)
                        .build();

        return ResponseEntity.ok(response);
    }
}