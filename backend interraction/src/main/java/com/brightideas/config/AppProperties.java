package com.brightideas.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Typed view of the "app.*" block of application.yml. */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Cors cors, Payment payment, Seed seed) {

    public record Jwt(String secret, long expirationMinutes) {}

    public record Cors(List<String> allowedOrigins) {}

    public record Payment(String webhookSecret, boolean mockAutoConfirm, String currency) {}

    public record Seed(boolean enabled) {}
}
