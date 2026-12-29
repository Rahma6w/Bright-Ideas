package com.brightideas.service;

/* Bright Ideas — Service métier (AuthService) implémentant les règles applicatives et validations. */
import com.brightideas.dto.*;
import com.brightideas.entity.*;
import com.brightideas.repository.UserRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

@Service
/** Définition de class AuthService. */
public class AuthService {
    private static final String INVALID_CREDENTIALS = "Incorrect email or password.";
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    /** Compared when the e-mail is unknown, so both cases take a similar time. */
    private final String unknownUserHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository; this.passwordEncoder = passwordEncoder; this.tokenService = tokenService;
        this.unknownUserHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    /** Méthode register : exécute cette opération métier. */
    public AuthResponse register(RegisterRequest request) {
        String email = Emails.normalize(request.email());
        String username = request.username().toLowerCase(Locale.ROOT);
        checkAvailable(email, username);
        User user = new User(request.name().trim(), username, email, passwordEncoder.encode(request.password()), Role.USER);
        try { user = userRepository.save(user); }
        catch (DuplicateKeyException ex) {
            // Two registrations at the same moment: the unique index decides.
            checkAvailable(email, username);
            throw ex;
        }
        return signedIn(user);
    }

    /** Méthode login : exécute cette opération métier. */
    public AuthResponse login(LoginRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) throw invalidCredentials();
        User user = userRepository.findByEmail(Emails.normalize(request.email())).orElse(null);
        boolean matches = passwordEncoder.matches(request.password(), user != null ? user.getPasswordHash() : unknownUserHash);
        if (user == null || !matches) throw invalidCredentials();
        if (user.getStatus() != AccountStatus.ACTIVE) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This account is not active.");
        return signedIn(user);
    }

    private AuthResponse signedIn(User user) { return new AuthResponse(tokenService.createToken(user), UserResponse.from(user)); }
    /** Méthode checkAvailable : exécute cette opération métier. */
    private void checkAvailable(String email, String username) {
        if (userRepository.existsByEmail(email)) throw new ConflictException("email", "An account with this email already exists.");
        if (userRepository.existsByUsername(username)) throw new ConflictException("username", "This username is already taken.");
    }
    private ResponseStatusException invalidCredentials() { return new ResponseStatusException(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS); }
}
