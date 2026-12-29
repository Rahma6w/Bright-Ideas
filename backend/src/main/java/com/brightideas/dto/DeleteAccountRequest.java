package com.brightideas.dto;

/* Bright Ideas — DTO (DeleteAccountRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Définition de record DeleteAccountRequest. */
public record DeleteAccountRequest(
    @NotBlank(message = "Enter your password.") @Size(max = 200, message = "This password is too long.") String password,
    @NotBlank(message = "Type DELETE to confirm.") @Size(max = 20, message = "Type DELETE to confirm.") String confirmation) { }
