package com.brightideas.dto;

/* Bright Ideas — DTO (AdminUserRow) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.AccountStatus;
import com.brightideas.entity.Role;
import com.brightideas.entity.User;
import java.time.Instant;

/** A member as staff see them. Never the password or its hash. */
public record AdminUserRow(String userId, String name, String username, String email, Role role, AccountStatus status, Instant createdAt) {
    /** Méthode from : exécute cette opération métier. */
    public static AdminUserRow from(User user) {
        return new AdminUserRow(user.getUserId(), user.getName(), user.getUsername(), user.getEmail(), user.getRole(), user.getStatus(), Times.instant(user.getCreatedAt()));
    }
}
