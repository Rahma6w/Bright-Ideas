package com.ideaworkshop.auth.session;

import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.security.AuthPrincipal;
import com.ideaworkshop.auth.security.RateLimiter;
import com.ideaworkshop.auth.security.SessionManager;
import com.ideaworkshop.auth.user.Emails;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SessionManager sessions;
    private final RateLimiter rateLimiter;
    private final UserRepository users;

    public AuthController(AuthService authService, SessionManager sessions,
                          RateLimiter rateLimiter, UserRepository users) {
        this.authService = authService;
        this.sessions = sessions;
        this.rateLimiter = rateLimiter;
        this.users = users;
    }

    @GetMapping("/csrf")
    public CsrfResponse csrf(CsrfToken token) {
        return new CsrfResponse(token.getHeaderName(), token.getToken());
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse register(@Valid @RequestBody RegisterRequest body, HttpServletRequest request) {
        rateLimiter.check("register:" + request.getRemoteAddr(), 10);
        authService.register(body);
        return new MessageResponse("Your account is ready. You can now sign in.");
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest body,
                              HttpServletRequest request, HttpServletResponse response) {
        String accountKey = "login:" + request.getRemoteAddr() + ":" + Emails.normalize(body.email());
        rateLimiter.check("login:" + request.getRemoteAddr(), 30);
        rateLimiter.check(accountKey, 5);
        User user = authService.authenticate(body);
        rateLimiter.reset(accountKey);
        sessions.open(AuthPrincipal.of(user), request, response);
        return UserResponse.of(user);
    }

    @PostMapping("/guest")
    public UserResponse enterAsGuest(HttpServletRequest request, HttpServletResponse response) {
        sessions.open(AuthPrincipal.guest(), request, response);
        return UserResponse.guest();
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        sessions.close(request);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal AuthPrincipal principal) {
        if (principal.isGuest()) {
            return UserResponse.guest();
        }
        return users.findById(principal.userId())
                .map(UserResponse::of)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "You need to sign in to continue."));
    }

    public record CsrfResponse(String headerName, String token) {
    }
}
