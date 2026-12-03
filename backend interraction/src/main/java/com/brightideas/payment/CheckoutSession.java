package com.brightideas.payment;

import com.brightideas.entity.PaymentStatus;

/**
 * Answer of the payment service.
 *
 * @param providerReference id the provider will send back in its webhook
 * @param checkoutUrl       page where the user pays (null when there is none)
 * @param initialStatus     PENDING when the result will arrive by webhook, PAID/FAILED when already known
 */
public record CheckoutSession(String providerReference, String checkoutUrl, PaymentStatus initialStatus) {}
