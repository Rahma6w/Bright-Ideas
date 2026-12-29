package com.brightideas.service;

/* Bright Ideas — Service métier (AccountService) implémentant les règles applicatives et validations. */
import com.brightideas.dto.ChangePasswordRequest;
import com.brightideas.dto.DeleteAccountRequest;
import com.brightideas.entity.*;
import com.brightideas.repository.UserRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

/**
 * "Delete my account" (from Elaa's module): the member types their password and the word DELETE.
 * Personal data is erased and the account can no longer sign in; the ideas disappear, saved ideas are removed.
 * The user row itself is kept (anonymised) so comments and gifts that point to it never break.
 */
@Service
/** Définition de class AccountService. */
public class AccountService {
    static final String CONFIRMATION_WORD = "DELETE";
    private final UserRepository users; private final MongoTemplate mongo; private final PasswordEncoder passwordEncoder; private final RateLimiter rateLimiter;

    public AccountService(UserRepository users, MongoTemplate mongo, PasswordEncoder passwordEncoder, RateLimiter rateLimiter) {
        this.users = users; this.mongo = mongo; this.passwordEncoder = passwordEncoder; this.rateLimiter = rateLimiter;
    }

    /** Méthode delete : exécute cette opération métier. */
    public void delete(String userId, DeleteAccountRequest request) {
        rateLimiter.check("delete-account:" + userId, 5);
        User user = users.findById(userId).filter(u -> u.getStatus() == AccountStatus.ACTIVE)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found."));
        if (user.getRole() == Role.ADMIN) throw new ResponseStatusException(HttpStatus.CONFLICT, "Administrator accounts can't be deleted here.");
        if (!CONFIRMATION_WORD.equals(request.confirmation().trim().toUpperCase(Locale.ROOT)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type " + CONFIRMATION_WORD + " to confirm.");
        // bcrypt only reads 72 bytes: a longer password cannot be the right one.
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72 || !passwordEncoder.matches(request.password(), user.getPasswordHash()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect password.");

        mongo.updateMulti(Query.query(Criteria.where("userId").is(userId)), new Update().set("status", PostStatus.DELETED), Post.class);
        mongo.remove(Query.query(Criteria.where("userId").is(userId)), SavedPost.class);
        mongo.remove(Query.query(Criteria.where("userId").is(userId)), Project.class);
        user.anonymise(passwordEncoder.encode(UUID.randomUUID().toString()));
        users.save(user);
    }

    /** Changing the password signs the member out everywhere: old tokens stop working (credentialsVersion). */
    public void changePassword(String userId, ChangePasswordRequest request) {
        rateLimiter.check("change-password:" + userId, 5);
        User user = users.findById(userId).filter(u -> u.getStatus() == AccountStatus.ACTIVE)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found."));
        if (request.currentPassword().getBytes(StandardCharsets.UTF_8).length > 72 || !passwordEncoder.matches(request.currentPassword(), user.getPasswordHash()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Your current password is incorrect.");
        user.changePassword(passwordEncoder.encode(request.newPassword()));
        users.save(user);
    }
}
