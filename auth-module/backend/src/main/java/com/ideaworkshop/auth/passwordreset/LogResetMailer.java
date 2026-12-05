package com.ideaworkshop.auth.passwordreset;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Développement uniquement : le lien contient un secret, ne jamais activer en production. */
@Component
@ConditionalOnProperty(name = "app.mail.mode", havingValue = "log")
class LogResetMailer {

    private static final Logger LOG = LoggerFactory.getLogger(LogResetMailer.class);

    @EventListener
    public void send(ResetRequested event) {
        LOG.warn("[DEV MAIL] Password reset link for {}: {}", event.email(), event.link());
    }
}
