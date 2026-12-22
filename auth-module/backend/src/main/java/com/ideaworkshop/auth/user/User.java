package com.ideaworkshop.auth.user;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document("users")
public class User {

    @Id
    private String id;

    @Field("full_name")
    private String fullName;

    @Indexed(unique = true)
    private String email;

    @Field("password_hash")
    private String passwordHash;

    private Role role;

    /** Absent dans les anciens documents : getStatus() renvoie alors ACTIVE. */
    @Field("status")
    private AccountStatus status;

    @Field("suspended_at")
    private Instant suspendedAt;

    /** Incrémenté à chaque changement de mot de passe : invalide les sessions ouvertes. */
    @Field("credentials_version")
    private int credentialsVersion;

    @Field("created_at")
    private Instant createdAt;

    @Field("updated_at")
    private Instant updatedAt;

    protected User() {
    }

    public User(String fullName, String email, String passwordHash) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = Role.MEMBER;
        this.status = AccountStatus.ACTIVE;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void changePassword(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
        this.credentialsVersion++;
        this.updatedAt = Instant.now();
    }

    /**
     * Suspend le compte. credentialsVersion augmente : CredentialsVersionFilter ferme alors
     * toutes les sessions ouvertes de cet utilisateur à sa prochaine requête.
     */
    public void suspend(Instant now) {
        this.status = AccountStatus.SUSPENDED;
        this.suspendedAt = now;
        this.credentialsVersion++;
        this.updatedAt = now;
    }

    public void reactivate(Instant now) {
        this.status = AccountStatus.ACTIVE;
        this.suspendedAt = null;
        this.updatedAt = now;
    }

    public AccountStatus getStatus() {
        return status == null ? AccountStatus.ACTIVE : status;
    }

    public boolean isSuspended() {
        return getStatus() == AccountStatus.SUSPENDED;
    }

    public Instant getSuspendedAt() {
        return suspendedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public int getCredentialsVersion() {
        return credentialsVersion;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
