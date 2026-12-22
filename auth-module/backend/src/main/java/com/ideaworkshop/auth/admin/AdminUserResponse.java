package com.ideaworkshop.auth.admin;

import com.ideaworkshop.auth.user.AccountStatus;
import com.ideaworkshop.auth.user.Role;
import com.ideaworkshop.auth.user.User;
import java.time.Instant;

/** Données d'un compte visibles par un administrateur. Jamais le mot de passe ni son empreinte. */
public record AdminUserResponse(String id, String fullName, String email, Role role,
                                AccountStatus status, Instant createdAt, Instant updatedAt,
                                Instant suspendedAt) {

    public static AdminUserResponse of(User user) {
        return new AdminUserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole(),
                user.getStatus(), user.getCreatedAt(), user.getUpdatedAt(), user.getSuspendedAt());
    }
}
