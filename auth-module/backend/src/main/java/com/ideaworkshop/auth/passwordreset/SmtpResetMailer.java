package com.ideaworkshop.auth.passwordreset;

import com.ideaworkshop.auth.config.AppProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.mail.mode", havingValue = "smtp")
class SmtpResetMailer {

    private final JavaMailSender mailSender;
    private final AppProperties properties;

    SmtpResetMailer(JavaMailSender mailSender, AppProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    @Async
    @EventListener
    public void send(ResetRequested event) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(properties.mail().from());
        message.setTo(event.email());
        message.setSubject("Reset your password");
        message.setText("""
                Someone asked to reset the password for your account.

                Choose a new password here (the link expires in %d minutes):
                %s

                If this wasn't you, you can ignore this email.
                """.formatted(properties.resetTokenValidity().toMinutes(), event.link()));
        mailSender.send(message);
    }
}
