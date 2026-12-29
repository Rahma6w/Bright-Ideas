package com.brightideas.dto;

/* Bright Ideas — DTO (ChangePasswordRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A signed-in member picks a new password: the current one is asked again, the new one follows the sign-up rules. */
public record ChangePasswordRequest(
    @NotBlank(message = "Enter your current password.") @Size(max = 200, message = "This password is too long.") String currentPassword,
    @ValidPassword String newPassword) { }
