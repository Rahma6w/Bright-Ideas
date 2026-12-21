package com.brightideas.controller;

import org.springframework.security.oauth2.jwt.Jwt;

/** The token subject is the userId. Public routes receive no token for guests. */
final class CurrentUser {
    private CurrentUser() {}
    static String userId(Jwt jwt) { return jwt == null ? null : jwt.getSubject(); }
}
