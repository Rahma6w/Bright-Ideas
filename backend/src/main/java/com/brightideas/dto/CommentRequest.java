package com.brightideas.dto;

/* Bright Ideas — DTO (CommentRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Définition de record CommentRequest. */
public record CommentRequest(@NotBlank(message = "Write something first.") @Size(max = 1000, message = "Keep replies under 1000 characters.") String body) { }
