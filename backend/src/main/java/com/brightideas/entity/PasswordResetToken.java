package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (PasswordResetToken) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

/** One token per user (the id is the user id). Only the SHA-256 hash is stored. */
@Document("password_reset_tokens")
/** Définition de class PasswordResetToken. */
public class PasswordResetToken {
    @Id
    private String userId;
    @Indexed(unique = true) private String tokenHash;
    /** MongoDB deletes the document automatically after this date. */
    @Indexed(expireAfterSeconds = 0) private Instant expiresAt;

    protected PasswordResetToken() {}
    public PasswordResetToken(String userId, String tokenHash, Instant expiresAt) {
        this.userId = userId; this.tokenHash = tokenHash; this.expiresAt = expiresAt;
    }
    public String getUserId() { return userId; }
    public String getTokenHash() { return tokenHash; }
    public Instant getExpiresAt() { return expiresAt; }
}
