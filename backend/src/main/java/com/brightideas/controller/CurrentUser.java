package com.brightideas.controller;

/* Bright Ideas — Contrôleur REST (CurrentUser) exposant les endpoints HTTP de ce module. */
import org.springframework.security.oauth2.jwt.Jwt;

/** The token subject is the userId. Public routes receive no token for guests. */
final class CurrentUser {
    private CurrentUser() {}
    static String userId(Jwt jwt) { return jwt == null ? null : jwt.getSubject(); }
}
