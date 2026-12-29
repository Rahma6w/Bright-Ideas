package com.brightideas.dto;

/* Bright Ideas — DTO (ReportDecisionRequest) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.ReportStatus;
import jakarta.validation.constraints.NotNull;

/** Définition de record ReportDecisionRequest. */
public record ReportDecisionRequest(@NotNull(message = "Choose a status.") ReportStatus status) { }
