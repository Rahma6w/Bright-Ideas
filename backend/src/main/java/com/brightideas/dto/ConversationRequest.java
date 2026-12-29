package com.brightideas.dto;

/* Bright Ideas — DTO (ConversationRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.NotBlank;

/** Définition de record ConversationRequest. */
public record ConversationRequest(@NotBlank(message = "Choose who to write to.") String userId) { }
