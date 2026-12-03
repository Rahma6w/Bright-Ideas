package com.brightideas.entity;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** A credit purchase handled by the external payment service. */
@Document(collection = "payments")
@CompoundIndex(name = "user_createdAt", def = "{'userId': 1, 'createdAt': -1}")
public class Payment {

    @Id
    private String id;

    private String userId;
    private String packId;
    private long credits;
    private long amountCents;
    private String currency;
    private PaymentStatus status = PaymentStatus.PENDING;

    /** Identifier given by the payment service. The webhook finds the payment with it. */
    @Indexed(unique = true, sparse = true)
    private String providerReference;

    private String checkoutUrl;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getPackId() { return packId; }
    public void setPackId(String packId) { this.packId = packId; }

    public long getCredits() { return credits; }
    public void setCredits(long credits) { this.credits = credits; }

    public long getAmountCents() { return amountCents; }
    public void setAmountCents(long amountCents) { this.amountCents = amountCents; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    public String getProviderReference() { return providerReference; }
    public void setProviderReference(String providerReference) { this.providerReference = providerReference; }

    public String getCheckoutUrl() { return checkoutUrl; }
    public void setCheckoutUrl(String checkoutUrl) { this.checkoutUrl = checkoutUrl; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
