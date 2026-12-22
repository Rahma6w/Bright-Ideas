package com.ideaworkshop.auth.session;

import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.user.Emails;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Incorrect email or password.";

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    /** Comparé quand l'e-mail est inconnu, pour que la durée de réponse reste similaire. */
    private final String unknownUserHash;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.unknownUserHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    public User register(RegisterRequest request) {
        String email = Emails.normalize(request.email());
        if (users.existsByEmail(email)) {
            throw emailAlreadyUsed();
        }
        User user = new User(request.fullName().trim(), email, passwordEncoder.encode(request.password()));
        try {
            return users.save(user);
        } catch (DataIntegrityViolationException exception) {
            // Deux inscriptions simultanées : l'index unique de la base tranche.
            throw emailAlreadyUsed();
        }
    }

    public User authenticate(LoginRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS);
        }
        User user = users.findByEmail(Emails.normalize(request.email())).orElse(null);
        String hash = user != null ? user.getPasswordHash() : unknownUserHash;
        boolean matches = passwordEncoder.matches(request.password(), hash);
        if (user == null || !matches) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS);
        }
        // Vérifié après le mot de passe : on ne révèle l'état du compte qu'à son propriétaire.
        if (user.isSuspended()) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "This account has been suspended. Please contact the administrators.");
        }
        return user;
    }

    private static ApiException emailAlreadyUsed() {
        String message = "An account with this email already exists.";
        return new ApiException(HttpStatus.CONFLICT, message, Map.of("email", message));
    }
}
