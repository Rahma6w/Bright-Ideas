package com.brightideas.controller;

import com.brightideas.config.AppProperties;
import com.brightideas.dto.PaymentWebhookEvent;
import com.brightideas.exception.BadRequestException;
import com.brightideas.exception.UnauthorizedException;
import com.brightideas.payment.WebhookSignature;
import com.brightideas.service.CreditService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Receives the payment status from the external payment service. */
@RestController
public class PaymentWebhookController {

    private final CreditService creditService;
    private final AppProperties properties;
    private final ObjectMapper objectMapper;

    public PaymentWebhookController(CreditService creditService, AppProperties properties, ObjectMapper objectMapper) {
        this.creditService = creditService;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    /**
     * The body must be signed: header "X-Signature" = HMAC-SHA256 (hex) of the raw body with the shared
     * secret (app.payment.webhook-secret). The raw text is checked before it is parsed.
     */
    @PostMapping("/api/payments/webhook")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void receive(
            @RequestBody String rawBody, @RequestHeader(value = "X-Signature", required = false) String signature) {
        if (!WebhookSignature.matches(properties.payment().webhookSecret(), rawBody, signature)) {
            throw new UnauthorizedException("Invalid webhook signature.");
        }
        PaymentWebhookEvent event;
        try {
            event = objectMapper.readValue(rawBody, PaymentWebhookEvent.class);
        } catch (JsonProcessingException | IllegalArgumentException e) {
            throw new BadRequestException("Invalid webhook body.");
        }
        if (event.providerReference() == null || event.providerReference().isBlank() || event.status() == null) {
            throw new BadRequestException("providerReference and status are required.");
        }
        creditService.applyPaymentResult(event.providerReference(), event.status());
    }
}
