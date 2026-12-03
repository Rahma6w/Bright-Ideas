package com.brightideas.repository;

import com.brightideas.entity.Payment;
import com.brightideas.entity.PaymentStatus;
import java.util.Optional;

public interface PaymentRepositoryCustom {

    /**
     * Atomically moves a payment from PENDING to the given status. Empty when the payment does not exist
     * or was already settled, which makes webhook retries harmless (credits are never granted twice).
     */
    Optional<Payment> transitionFromPending(String providerReference, PaymentStatus newStatus);
}
