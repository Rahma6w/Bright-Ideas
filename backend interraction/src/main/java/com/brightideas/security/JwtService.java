package com.brightideas.security;

import com.brightideas.config.AppProperties;
import com.brightideas.entity.Role;
import com.brightideas.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

/** Creates and validates the signed JWTs used by the web and mobile clients. */
@Component
public class JwtService {

    private final SecretKey key;
    private final Duration lifetime;

    public JwtService(AppProperties properties) {
        byte[] secret = properties.jwt().secret().getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32) {
            throw new IllegalStateException("app.jwt.secret must be at least 32 bytes long.");
        }
        this.key = Keys.hmacShaKeyFor(secret);
        this.lifetime = Duration.ofMinutes(properties.jwt().expirationMinutes());
    }

    public IssuedToken issue(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(lifetime);
        String token = Jwts.builder()
                .subject(user.getId())
                .claim("email", user.getEmail())
                .claim("roles", user.getRoles().stream().map(Role::name).toList())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(key)
                .compact();
        return new IssuedToken(token, expiresAt);
    }

    /** Empty when the token is malformed, tampered with or expired. */
    public Optional<AuthenticatedUser> parse(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            Set<Role> roles = EnumSet.noneOf(Role.class);
            Object rawRoles = claims.get("roles");
            if (rawRoles instanceof List<?> names) {
                for (Object name : names) {
                    roles.add(Role.valueOf(String.valueOf(name)));
                }
            }
            return Optional.of(new AuthenticatedUser(claims.getSubject(), claims.get("email", String.class), roles));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
