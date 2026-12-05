package com.ideaworkshop.auth.security;

import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Ferme les sessions d'un compte supprimé ou dont le mot de passe a changé. */
class CredentialsVersionFilter extends OncePerRequestFilter {

    private final UserRepository users;

    CredentialsVersionFilter(UserRepository users) {
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.getPrincipal() instanceof AuthPrincipal principal
                && !principal.isGuest()
                && !isCurrent(principal)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            SecurityContextHolder.clearContext();
        }
        chain.doFilter(request, response);
    }

    private boolean isCurrent(AuthPrincipal principal) {
        return users.findById(principal.userId())
                .map(User::getCredentialsVersion)
                .filter(version -> version == principal.credentialsVersion())
                .isPresent();
    }
}
