package com.brightideas.security;

import com.brightideas.entity.Role;
import java.util.List;
import java.util.Set;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/** Principal built from the JWT. Controllers receive it with @AuthenticationPrincipal. */
public record AuthenticatedUser(String id, String email, Set<Role> roles) {

    public List<GrantedAuthority> authorities() {
        return roles.stream()
                .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .toList();
    }
}
