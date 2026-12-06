package com.brightideas.controller;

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
public class AuthController {
    private final AuthService authService; private final PasswordResetService passwordResetService;
    private final ProfileService profileService; private final RateLimiter rateLimiter;
    public AuthController(AuthService authService, PasswordResetService passwordResetService, ProfileService profileService, RateLimiter rateLimiter) {
        this.authService = authService; this.passwordResetService = passwordResetService; this.profileService = profileService; this.rateLimiter = rateLimiter;
    }

    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request, HttpServletRequest http) {
        rateLimiter.check("register:" + http.getRemoteAddr(), 10);
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        String accountKey = "login:" + http.getRemoteAddr() + ":" + key(request.email());
        rateLimiter.check("login:" + http.getRemoteAddr(), 30);
        rateLimiter.check(accountKey, 5);
        AuthResponse response = authService.login(request);
        rateLimiter.reset(accountKey);
        return response;
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request, HttpServletRequest http) {
        rateLimiter.check("forgot:" + http.getRemoteAddr(), 5);
        rateLimiter.check("forgot-account:" + key(request.email()), 3);
        passwordResetService.requestReset(request.email());
        return new MessageResponse("If an account exists for this email, a reset link is on its way.");
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request, HttpServletRequest http) {
        rateLimiter.check("reset:" + http.getRemoteAddr(), 10);
        passwordResetService.resetPassword(request.token(), request.password());
        return new MessageResponse("Your password has been updated. You can now sign in.");
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) { return profileService.me(CurrentUser.userId(jwt)); }

    private static String key(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
