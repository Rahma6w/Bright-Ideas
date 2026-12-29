package com.brightideas.dto;

/* Bright Ideas — DTO (ForgotPasswordRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Définition de record ForgotPasswordRequest. */
public record ForgotPasswordRequest(
    @NotBlank(message = "Enter your email.") @Email(regexp = "^\\s*[^@\\s]+@[^@\\s]+\\.[^@\\s]+\\s*$", message = "Enter a valid email address.") @Size(max = 120, message = "This email is too long.") String email
) { }
