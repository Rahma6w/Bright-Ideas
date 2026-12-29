package com.brightideas.controller;

/* Bright Ideas — Contrôleur REST (AccountController) exposant les endpoints HTTP de ce module. */
import com.brightideas.dto.ChangePasswordRequest;
import com.brightideas.dto.DeleteAccountRequest;
import com.brightideas.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import static com.brightideas.controller.CurrentUser.userId;

/** "Delete my account". Signed-in members only (SecurityConfig: anyRequest().authenticated()). */
@RestController @RequestMapping("/api/account")
/** Définition de class AccountController. */
public class AccountController {
    private final AccountService account;
    public AccountController(AccountService account) { this.account = account; }

    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/delete") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Valid @RequestBody DeleteAccountRequest request, @AuthenticationPrincipal Jwt jwt) { account.delete(userId(jwt), request); }

    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/password") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody ChangePasswordRequest request, @AuthenticationPrincipal Jwt jwt) { account.changePassword(userId(jwt), request); }
}
