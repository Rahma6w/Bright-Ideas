package com.brightideas.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.brightideas.config.AppProperties;
import com.brightideas.entity.Role;
import com.brightideas.entity.User;
import java.util.List;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static AppProperties properties(String secret, long minutes) {
        return new AppProperties(
                new AppProperties.Jwt(secret, minutes),
                new AppProperties.Cors(List.of("http://localhost:3000")),
                new AppProperties.Payment("webhook-secret", true, "USD"),
                new AppProperties.Seed(false));
    }

    private static User user() {
        User user = new User();
        user.setId("u1");
        user.setEmail("a@example.com");
        return user;
    }

    @Test
    void issuedTokenCanBeParsedBack() {
        JwtService service = new JwtService(properties("0123456789-0123456789-0123456789-xx", 60));
        IssuedToken token = service.issue(user());

        AuthenticatedUser parsed = service.parse(token.value()).orElseThrow();

        assertEquals("u1", parsed.id());
        assertEquals("a@example.com", parsed.email());
        assertTrue(parsed.roles().contains(Role.USER));
    }

    @Test
    void rejectsGarbageExpiredAndForeignTokens() {
        JwtService service = new JwtService(properties("0123456789-0123456789-0123456789-xx", 60));
        JwtService other = new JwtService(properties("another-secret-another-secret-123456", 60));
        JwtService expired = new JwtService(properties("0123456789-0123456789-0123456789-xx", -1));

        assertTrue(service.parse("not-a-token").isEmpty());
        assertTrue(service.parse(other.issue(user()).value()).isEmpty());
        assertTrue(service.parse(expired.issue(user()).value()).isEmpty());
    }

    @Test
    void refusesAShortSecret() {
        assertThrows(IllegalStateException.class, () -> new JwtService(properties("too-short", 60)));
    }
}
