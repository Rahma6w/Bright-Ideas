package com.ideaworkshop.auth.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app")
public record AppProperties(String frontendUrl, Duration resetTokenValidity, Mail mail) {

    public record Mail(String mode, String from) {
    }
}
