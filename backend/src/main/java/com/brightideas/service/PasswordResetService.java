package com.brightideas.service;

/* Bright Ideas — Service métier (PasswordResetService) implémentant les règles applicatives et validations. */
import com.brightideas.entity.PasswordResetToken;
import com.brightideas.entity.User;
import com.brightideas.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
/** Définition de class PasswordResetService. */
public class PasswordResetService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher events;
    private final String frontendUrl;
    private final Duration validity;

    public PasswordResetService(UserRepository userRepository, MongoTemplate mongoTemplate, PasswordEncoder passwordEncoder, ApplicationEventPublisher events,
            @Value("${app.frontend-url}") String frontendUrl, @Value("${app.reset-token-validity:30m}") Duration validity) {
        this.userRepository = userRepository; this.mongoTemplate = mongoTemplate; this.passwordEncoder = passwordEncoder; this.events = events;
        this.frontendUrl = frontendUrl; this.validity = validity;
    }

    /** Never reveals whether the account exists. A new link replaces the previous one. */
    public void requestReset(String email) {
        userRepository.findByEmail(Emails.normalize(email)).ifPresent(this::issueToken);
    }

    /** Méthode resetPassword : exécute cette opération métier. */
    public void resetPassword(String token, String newPassword) {
        // Find and delete in one atomic step, so a link works only once.
        Query validToken = Query.query(Criteria.where("tokenHash").is(hash(token)).and("expiresAt").gt(Instant.now()));
        PasswordResetToken consumed = mongoTemplate.findAndRemove(validToken, PasswordResetToken.class);
        if (consumed == null) throw invalidLink();
        User user = userRepository.findById(consumed.getUserId()).orElseThrow(this::invalidLink);
        user.changePassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /** Méthode issueToken : exécute cette opération métier. */
    private void issueToken(User user) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        mongoTemplate.save(new PasswordResetToken(user.getUserId(), hash(token), Instant.now().plus(validity)));
        // Everything after "#" stays in the browser: the token never reaches server logs.
        events.publishEvent(new ResetRequested(user.getEmail(), frontendUrl + "/#/reset-password?token=" + token));
    }
    /** Méthode hash : exécute cette opération métier. */
    private static String hash(String token) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException ex) { throw new IllegalStateException("SHA-256 is not available", ex); }
    }
    private ResponseStatusException invalidLink() { return new ResponseStatusException(HttpStatus.BAD_REQUEST, "This reset link is invalid or has expired. Please request a new one."); }
}
