package com.ideaworkshop.auth.session;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Enter your email.")
        @Size(max = 254, message = "This email is too long.")
        String email,

        @NotBlank(message = "Enter your password.")
        @Size(max = 200, message = "This password is too long.")
        String password) {
}
