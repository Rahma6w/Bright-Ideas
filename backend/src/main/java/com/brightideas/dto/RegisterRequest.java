package com.brightideas.dto;

/* Bright Ideas — DTO (RegisterRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Définition de record RegisterRequest. */
public record RegisterRequest(
    @NotBlank(message = "Enter your full name.") @Size(min = 2, max = 80, message = "Use between 2 and 80 characters.") String name,
    @NotBlank(message = "Choose a username.") @Pattern(regexp = "^[A-Za-z0-9_.-]{3,30}$", message = "Use 3 to 30 letters, numbers, dots, dashes or underscores.") String username,
    @NotBlank(message = "Enter your email.") @Email(regexp = "^\\s*[^@\\s]+@[^@\\s]+\\.[^@\\s]+\\s*$", message = "Enter a valid email address.") @Size(max = 120, message = "This email is too long.") String email,
    @ValidPassword String password
) { }
