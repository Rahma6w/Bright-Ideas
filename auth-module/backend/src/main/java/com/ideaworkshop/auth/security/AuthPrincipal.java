package com.ideaworkshop.auth.security;

import com.ideaworkshop.auth.user.Role;
import com.ideaworkshop.auth.user.User;
import java.io.Serializable;

/** Identité conservée en session. Aucune donnée sensible. Un invité n'a pas d'identifiant. */
public record AuthPrincipal(String userId, Role role, int credentialsVersion) implements Serializable {

    public static AuthPrincipal of(User user) {
        return new AuthPrincipal(user.getId(), user.getRole(), user.getCredentialsVersion());
    }

    public static AuthPrincipal guest() {
        return new AuthPrincipal(null, Role.GUEST, 0);
    }

    public boolean isGuest() {
        return role == Role.GUEST;
    }
}
