package com.brightideas.payment;

import com.brightideas.entity.PaymentStatus;
import java.util.UUID;

/** Development gateway: no money moves. Marks payments as paid at once, or leaves them pending. */
public class MockPaymentGateway implements PaymentGateway {

    private final boolean autoConfirm;

    public MockPaymentGateway(boolean autoConfirm) {
        this.autoConfirm = autoConfirm;
    }

    @Override
    public CheckoutSession createCheckout(CheckoutRequest request) {
        String reference = "mock_" + UUID.randomUUID();
        return new CheckoutSession(reference, null, autoConfirm ? PaymentStatus.PAID : PaymentStatus.PENDING);
    }
}
