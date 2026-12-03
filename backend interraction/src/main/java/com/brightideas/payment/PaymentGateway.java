package com.brightideas.payment;

/**
 * Port to the external payment service (last box of the architecture diagram).
 * To use a real provider (Stripe, PayPal, Konnect...), declare a bean implementing this interface:
 * it replaces the mock one (see PaymentConfig).
 */
public interface PaymentGateway {

    CheckoutSession createCheckout(CheckoutRequest request);
}
