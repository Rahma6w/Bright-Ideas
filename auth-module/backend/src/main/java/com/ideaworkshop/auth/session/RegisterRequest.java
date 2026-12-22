package com.ideaworkshop.auth.session;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Enter your full name.")
        @Size(min = 2, max = 100, message = "Your name must be between 2 and 100 characters.")
        String fullName,

        @NotBlank(message = "Enter your email.")
        @Email(regexp = "^\\s*[^@\\s]+@[^@\\s]+\\.[^@\\s]+\\s*$", message = "Enter a valid email address.")
        @Size(max = 254, message = "This email is too long.")
        String email,

        @ValidPassword
        String password) {
}
