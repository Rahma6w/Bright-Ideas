package com.ideaworkshop.auth.passwordreset;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/** Un seul token par utilisateur : l'identifiant du document est celui du compte. */
@Document("password_reset_tokens")
class PasswordResetToken {

    @Id
    private String userId;

    /** Empreinte SHA-256 : le token en clair n'est jamais enregistré. */
    @Indexed(unique = true)
    @Field("token_hash")
    private String tokenHash;

    /** MongoDB supprime automatiquement le document après cette date. */
    @Indexed(expireAfterSeconds = 0)
    @Field("expires_at")
    private Instant expiresAt;

    @Field("created_at")
    private Instant createdAt;

    protected PasswordResetToken() {
    }

    PasswordResetToken(String userId, String tokenHash, Instant createdAt, Instant expiresAt) {
        this.userId = userId;
        this.tokenHash = tokenHash;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    String getUserId() {
        return userId;
    }
}
