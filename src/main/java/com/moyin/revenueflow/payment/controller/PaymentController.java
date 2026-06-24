package com.moyin.revenueflow.payment.controller;

import org.springframework.web.bind.annotation.*;

import com.moyin.revenueflow.common.dto.ApiResponse;
import com.moyin.revenueflow.payment.dto.PaymentWebhookRequest;
import com.moyin.revenueflow.payment.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/webhook")
    public ApiResponse<String> processWebhook(@RequestBody PaymentWebhookRequest request) {
        return paymentService.processWebhook(request);
    }
}