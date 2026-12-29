package com.brightideas.dto;

/* Bright Ideas — DTO (ReactionRequest) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.ReactionType;
import jakarta.validation.constraints.NotNull;

/** Définition de record ReactionRequest. */
public record ReactionRequest(@NotNull ReactionType type) { }
