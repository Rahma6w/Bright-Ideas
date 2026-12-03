package com.brightideas.dto;

import com.brightideas.entity.PaymentStatus;
import java.time.Instant;

/** "status" is the payment status; poll GET /api/credits/payments or /api/credits until it is "paid". */
public record PaymentResponse(
        String id,
        PaymentStatus status,
        long credits,
        long amountCents,
        String currency,
        String checkoutUrl,
        Instant createdAt) {}
