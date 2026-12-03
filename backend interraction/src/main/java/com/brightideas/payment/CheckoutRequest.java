package com.brightideas.payment;

public record CheckoutRequest(String paymentId, String userId, long amountCents, String currency, String description) {}
