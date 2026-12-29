package com.brightideas.dto;

/* Bright Ideas — DTO (BadgeDecisionRequest) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.BadgeRequestStatus;
import jakarta.validation.constraints.NotNull;

/** PENDING puts a decided request back in the queue (the Undo button). */
public record BadgeDecisionRequest(@NotNull(message = "Choose a status.") BadgeRequestStatus status) { }
