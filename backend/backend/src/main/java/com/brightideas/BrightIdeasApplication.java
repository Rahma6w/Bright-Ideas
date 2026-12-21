package com.brightideas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;

// Accounts live in MongoDB, so Spring's generated in-memory user is switched off.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableAsync
public class BrightIdeasApplication {
    public static void main(String[] args) { SpringApplication.run(BrightIdeasApplication.class, args); }
}
