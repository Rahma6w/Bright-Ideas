package com.brightideas;

/* Bright Ideas — Composant Java (BrightIdeasApplication) de l'application Bright Ideas. */
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;

// Accounts live in MongoDB, so Spring's generated in-memory user is switched off.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@org.springframework.scheduling.annotation.EnableScheduling
@EnableAsync
/** Définition de class BrightIdeasApplication. */
public class BrightIdeasApplication {
    public static void main(String[] args) { SpringApplication.run(BrightIdeasApplication.class, args); }
}
