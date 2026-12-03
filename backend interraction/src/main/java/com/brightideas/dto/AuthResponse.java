package com.brightideas.dto;

import java.time.Instant;

/** Send the token as "Authorization: Bearer {token}" on every protected call. */
public record AuthResponse(String token, String tokenType, Instant expiresAt, CurrentUserResponse user) {}
