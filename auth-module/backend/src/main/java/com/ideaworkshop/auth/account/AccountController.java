package com.ideaworkshop.auth.account;

import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.security.AuthPrincipal;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Route privée : réservée aux membres et administrateurs (voir SecurityConfig). */
@RestController
public class AccountController {

    private final UserRepository users;

    public AccountController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/api/account")
    public AccountResponse account(@AuthenticationPrincipal AuthPrincipal principal) {
        User user = users.findById(principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found."));
        return new AccountResponse(user.getEmail(), user.getCreatedAt());
    }

    public record AccountResponse(String email, Instant memberSince) {
    }
}
