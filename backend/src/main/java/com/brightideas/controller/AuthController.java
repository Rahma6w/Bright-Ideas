package com.brightideas.controller;

/* Bright Ideas — Contrôleur REST (AuthController) exposant les endpoints HTTP de ce module. */
import com.brightideas.dto.*;
import com.brightideas.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.Locale;

@RestController @RequestMapping("/api/auth")
/** Définition de class AuthController. */
public class AuthController {
    private final AuthService authService; private final PasswordResetService passwordResetService;
    private final ProfileService profileService; private final RateLimiter rateLimiter;
    public AuthController(AuthService authService, PasswordResetService passwordResetService, ProfileService profileService, RateLimiter rateLimiter) {
        this.authService = authService; this.passwordResetService = passwordResetService; this.profileService = profileService; this.rateLimiter = rateLimiter;
    }

    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    /** Méthode register : exécute cette opération métier. */
    public AuthResponse register(@Valid @RequestBody RegisterRequest request, HttpServletRequest http) {
        rateLimiter.check("register:" + http.getRemoteAddr(), 10);
        return authService.register(request);
    }

    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/login")
    /** Méthode login : exécute cette opération métier. */
    public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        String accountKey = "login:" + http.getRemoteAddr() + ":" + key(request.email());
        rateLimiter.check("login:" + http.getRemoteAddr(), 30);
        rateLimiter.check(accountKey, 5);
        AuthResponse response = authService.login(request);
        rateLimiter.reset(accountKey);
        return response;
    }

    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/forgot-password")
    /** Méthode forgotPassword : exécute cette opération métier. */
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request, HttpServletRequest http) {
        rateLimiter.check("forgot:" + http.getRemoteAddr(), 5);
        rateLimiter.check("forgot-account:" + key(request.email()), 3);
        passwordResetService.requestReset(request.email());
        return new MessageResponse("If an account exists for this email, a reset link is on its way.");
    }

    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/reset-password")
    /** Méthode resetPassword : exécute cette opération métier. */
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request, HttpServletRequest http) {
        rateLimiter.check("reset:" + http.getRemoteAddr(), 10);
        passwordResetService.resetPassword(request.token(), request.password());
        return new MessageResponse("Your password has been updated. You can now sign in.");
    }

    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) { return profileService.me(CurrentUser.userId(jwt)); }

    private static String key(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
