package com.brightideas.service;

/* Bright Ideas — Service métier (LogResetMailer) implémentant les règles applicatives et validations. */
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Development only: the link is a secret, so never use this mode in production. */
@Component
@ConditionalOnProperty(name = "app.mail.mode", havingValue = "log")
/** Définition de class LogResetMailer. */
public class LogResetMailer {
    private static final Logger log = LoggerFactory.getLogger(LogResetMailer.class);

    @EventListener
    public void send(ResetRequested event) { log.warn("[DEV MAIL] Password reset link for {}: {}", event.email(), event.link()); }
}
