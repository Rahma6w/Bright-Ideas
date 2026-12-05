package com.ideaworkshop.auth.passwordreset;

import com.ideaworkshop.auth.security.RateLimiter;
import com.ideaworkshop.auth.session.MessageResponse;
import com.ideaworkshop.auth.session.ValidPassword;
import com.ideaworkshop.auth.user.Emails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    private final PasswordResetService resetService;
    private final RateLimiter rateLimiter;

    public PasswordResetController(PasswordResetService resetService, RateLimiter rateLimiter) {
        this.resetService = resetService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest body,
                                          HttpServletRequest request) {
        rateLimiter.check("forgot:" + request.getRemoteAddr(), 5);
        rateLimiter.check("forgot-account:" + Emails.normalize(body.email()), 3);
        resetService.requestReset(body.email());
        return new MessageResponse("If an account exists for this email, a reset link is on its way.");
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest body,
                                         HttpServletRequest request) {
        rateLimiter.check("reset:" + request.getRemoteAddr(), 10);
        resetService.resetPassword(body.token(), body.password());
        return new MessageResponse("Your password has been updated. You can now sign in.");
    }

    public record ForgotPasswordRequest(
            @NotBlank(message = "Enter your email.")
            @Email(regexp = "^\\s*[^@\\s]+@[^@\\s]+\\.[^@\\s]+\\s*$", message = "Enter a valid email address.")
            @Size(max = 254, message = "This email is too long.")
            String email) {
    }

    public record ResetPasswordRequest(
            @NotBlank(message = "The reset token is missing.")
            @Size(max = 100, message = "The reset token is invalid.")
            String token,

            @ValidPassword
            String password) {
    }
}
