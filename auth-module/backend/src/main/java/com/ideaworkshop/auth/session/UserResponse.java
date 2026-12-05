package com.ideaworkshop.auth.session;

import com.ideaworkshop.auth.user.Role;
import com.ideaworkshop.auth.user.User;

/** Seules données d'un compte exposées par l'API. */
public record UserResponse(String id, String fullName, String email, Role role) {

    public static UserResponse of(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    public static UserResponse guest() {
        return new UserResponse(null, null, null, Role.GUEST);
    }
}
