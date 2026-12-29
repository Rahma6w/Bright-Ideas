package com.brightideas.dto;

/* Bright Ideas — DTO (ResetPasswordRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Définition de record ResetPasswordRequest. */
public record ResetPasswordRequest(
    @NotBlank(message = "The reset token is missing.") @Size(max = 100, message = "The reset token is invalid.") String token,
    @ValidPassword String password
) { }
