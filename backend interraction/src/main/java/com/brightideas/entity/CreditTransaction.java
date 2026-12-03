package com.brightideas.entity;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/** Ledger line of the Credits page. "amount" is signed: negative when credits leave the balance. */
@Document(collection = "credit_transactions")
@CompoundIndex(name = "user_createdAt", def = "{'userId': 1, 'createdAt': -1}")
public class CreditTransaction {

    @Id
    private String id;

    private String userId;
    private TransactionType type;
    private long amount;
    private String ideaId;
    private String paymentId;
    private Instant createdAt = Instant.now();

    public CreditTransaction() {
    }

    public CreditTransaction(String userId, TransactionType type, long amount, String ideaId, String paymentId) {
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.ideaId = ideaId;
        this.paymentId = paymentId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }

    public String getIdeaId() { return ideaId; }
    public void setIdeaId(String ideaId) { this.ideaId = ideaId; }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
