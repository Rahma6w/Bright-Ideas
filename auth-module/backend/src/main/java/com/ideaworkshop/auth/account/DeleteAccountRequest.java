package com.ideaworkshop.auth.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DeleteAccountRequest(
        @NotBlank(message = "Enter your password.")
        @Size(max = 200, message = "This password is too long.")
        String password,

        @NotBlank(message = "Type DELETE to confirm.")
        @Size(max = 20, message = "Type DELETE to confirm.")
        String confirmation) {
}
