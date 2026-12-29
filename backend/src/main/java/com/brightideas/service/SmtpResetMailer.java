package com.brightideas.service;

/* Bright Ideas — Service métier (SmtpResetMailer) implémentant les règles applicatives et validations. */
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.mail.mode", havingValue = "smtp")
/** Définition de class SmtpResetMailer. */
public class SmtpResetMailer {
    private final JavaMailSender mailSender;
    private final String from;
    public SmtpResetMailer(JavaMailSender mailSender, @Value("${app.mail.from}") String from) { this.mailSender = mailSender; this.from = from; }

    // Sent in the background so the response time does not reveal whether the account exists.
    @Async
    @EventListener
    /** Méthode send : exécute cette opération métier. */
    public void send(ResetRequested event) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(event.email());
        message.setSubject("Reset your Bright Ideas password");
        message.setText("Someone asked to reset the password for your account.\n\nChoose a new password here (the link expires soon):\n"
            + event.link() + "\n\nIf this wasn't you, you can ignore this e-mail.\n");
        mailSender.send(message);
    }
}
