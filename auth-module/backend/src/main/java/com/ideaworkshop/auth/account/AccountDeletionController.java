package com.ideaworkshop.auth.account;

import com.ideaworkshop.auth.security.AuthPrincipal;
import com.ideaworkshop.auth.security.RateLimiter;
import com.ideaworkshop.auth.security.SessionManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** POST /api/account/delete : réservé aux membres (SecurityConfig refuse déjà les invités). */
@RestController
public class AccountDeletionController {

    private final AccountDeletionService service;
    private final SessionManager sessions;
    private final RateLimiter rateLimiter;

    public AccountDeletionController(AccountDeletionService service, SessionManager sessions,
                                     RateLimiter rateLimiter) {
        this.service = service;
        this.sessions = sessions;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/api/account/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Valid @RequestBody DeleteAccountRequest body,
                       @AuthenticationPrincipal AuthPrincipal principal,
                       HttpServletRequest request) {
        // Limite les essais de mot de passe : 5 tentatives sur 15 minutes par compte.
        String key = "delete:" + principal.userId();
        rateLimiter.check(key, 5);
        service.delete(principal, body);
        rateLimiter.reset(key);
        // Termine la session courante. Les autres sessions du compte sont fermées par
        // CredentialsVersionFilter dès leur prochaine requête, car le compte n'existe plus.
        sessions.close(request);
    }
}
