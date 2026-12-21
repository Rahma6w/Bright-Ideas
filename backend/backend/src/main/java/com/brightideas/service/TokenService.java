package com.brightideas.service;

import com.brightideas.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;

@Service
public class TokenService {
    public static final String ISSUER = "bright-ideas";
    private final JwtEncoder encoder;
    private final Duration expiration;
    public TokenService(JwtEncoder encoder, @Value("${app.jwt.expiration:24h}") Duration expiration) { this.encoder = encoder; this.expiration = expiration; }

    public String createToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(ISSUER).issuedAt(now).expiresAt(now.plus(expiration)).subject(user.getUserId())
            .claim("scope", user.getRole().name()).claim("ver", user.getCredentialsVersion()).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
}
