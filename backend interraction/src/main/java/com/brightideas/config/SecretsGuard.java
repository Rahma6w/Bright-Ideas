package com.brightideas.config;

import jakarta.annotation.PostConstruct;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

/** Refuses to start in production with the development secrets from application.yml. */
@Component
public class SecretsGuard {

    private static final String DEV_MARKER = "dev-only";

    private final AppProperties properties;
    private final Environment environment;

    public SecretsGuard(AppProperties properties, Environment environment) {
        this.properties = properties;
        this.environment = environment;
    }

    @PostConstruct
    void check() {
        if (!environment.acceptsProfiles(Profiles.of("prod"))) {
            return;
        }
        if (properties.jwt().secret().startsWith(DEV_MARKER)
                || properties.payment().webhookSecret().startsWith(DEV_MARKER)) {
            throw new IllegalStateException(
                    "Set JWT_SECRET and PAYMENT_WEBHOOK_SECRET: the development defaults cannot be used with the prod profile.");
        }
        if (properties.seed().enabled()) {
            throw new IllegalStateException("Set SEED_ENABLED=false: demo accounts must not be created with the prod profile.");
        }
    }
}
