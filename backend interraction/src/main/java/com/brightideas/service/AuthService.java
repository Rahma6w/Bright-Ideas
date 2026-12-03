package com.brightideas.service;

import com.brightideas.dto.AuthResponse;
import com.brightideas.dto.LoginRequest;
import com.brightideas.dto.RegisterRequest;
import com.brightideas.entity.CreditTransaction;
import com.brightideas.entity.TransactionType;
import com.brightideas.entity.User;
import com.brightideas.exception.ConflictException;
import com.brightideas.exception.UnauthorizedException;
import com.brightideas.mapper.UserMapper;
import com.brightideas.repository.CreditTransactionRepository;
import com.brightideas.repository.UserRepository;
import com.brightideas.security.IssuedToken;
import com.brightideas.security.JwtService;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    public static final long WELCOME_BONUS_CREDITS = 50;

    private final UserRepository userRepository;
    private final CreditTransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            CreditTransactionRepository transactionRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = normaliseEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account already exists for this email.");
        }
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setName(request.name().trim());
        user.setBio("");
        user.setCredits(WELCOME_BONUS_CREDITS);
        User saved = userRepository.save(user); // the unique index also rejects a concurrent duplicate

        transactionRepository.save(
                new CreditTransaction(saved.getId(), TransactionType.WELCOME_BONUS, WELCOME_BONUS_CREDITS, null, null));
        return toAuthResponse(saved);
    }

    public AuthResponse login(LoginRequest request) {
        // Same message for an unknown email and a wrong password: do not reveal which accounts exist.
        User user = userRepository.findByEmail(normaliseEmail(request.email()))
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user) {
        IssuedToken token = jwtService.issue(user);
        return new AuthResponse(token.value(), "Bearer", token.expiresAt(), UserMapper.toCurrent(user));
    }

    private static String normaliseEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
