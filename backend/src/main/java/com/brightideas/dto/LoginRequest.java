package com.brightideas.dto;

/* Bright Ideas — DTO (LoginRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Définition de record LoginRequest. */
public record LoginRequest(
    @NotBlank(message = "Enter your email.") @Size(max = 120, message = "This email is too long.") String email,
    @NotBlank(message = "Enter your password.") @Size(max = 200, message = "This password is too long.") String password
) { }
