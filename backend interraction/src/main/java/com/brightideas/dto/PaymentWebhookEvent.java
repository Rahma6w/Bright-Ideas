package com.brightideas.dto;

import com.brightideas.entity.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Body sent by the payment service: { "providerReference": "...", "status": "paid" | "failed" }. */
public record PaymentWebhookEvent(@NotBlank String providerReference, @NotNull PaymentStatus status) {}
