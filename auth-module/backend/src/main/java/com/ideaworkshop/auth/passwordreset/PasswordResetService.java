package com.ideaworkshop.auth.passwordreset;

import com.ideaworkshop.auth.config.AppProperties;
import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.user.Emails;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import java.time.Clock;
import java.time.Instant;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetService {

    private final UserRepository users;
    private final MongoTemplate mongo;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher events;
    private final AppProperties properties;
    private final Clock clock;

    public PasswordResetService(UserRepository users, MongoTemplate mongo,
                                PasswordEncoder passwordEncoder, ApplicationEventPublisher events,
                                AppProperties properties, Clock clock) {
        this.users = users;
        this.mongo = mongo;
        this.passwordEncoder = passwordEncoder;
        this.events = events;
        this.properties = properties;
        this.clock = clock;
    }

    /** Ne signale jamais si le compte existe. Un nouveau lien annule le précédent. */
    public void requestReset(String email) {
        users.findByEmail(Emails.normalize(email)).ifPresent(this::issueToken);
    }

    public void resetPassword(String token, String newPassword) {
        // Recherche et suppression atomiques : un token ne peut servir qu'une fois.
        Query validToken = Query.query(Criteria.where("tokenHash").is(ResetTokens.hash(token))
                .and("expiresAt").gt(clock.instant()));
        PasswordResetToken consumed = mongo.findAndRemove(validToken, PasswordResetToken.class);
        if (consumed == null) {
            throw invalidLink();
        }
        User user = users.findById(consumed.getUserId()).orElseThrow(PasswordResetService::invalidLink);
        user.changePassword(passwordEncoder.encode(newPassword));
        users.save(user);
    }

    private void issueToken(User user) {
        String token = ResetTokens.generate();
        Instant now = clock.instant();
        // save() remplace l'éventuel token précédent de cet utilisateur.
        mongo.save(new PasswordResetToken(
                user.getId(), ResetTokens.hash(token), now, now.plus(properties.resetTokenValidity())));
        // Le token est placé après "#" : il n'apparaît ni dans les journaux HTTP ni dans l'en-tête Referer.
        String link = properties.frontendUrl() + "/reset-password#token=" + token;
        events.publishEvent(new ResetRequested(user.getEmail(), link));
    }

    private static ApiException invalidLink() {
        return new ApiException(HttpStatus.BAD_REQUEST,
                "This reset link is invalid or has expired. Please request a new one.");
    }
}
