package com.brightideas.security;

import java.time.Instant;

public record IssuedToken(String value, Instant expiresAt) {}
