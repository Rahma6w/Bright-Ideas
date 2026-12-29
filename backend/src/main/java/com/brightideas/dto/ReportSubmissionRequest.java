package com.brightideas.dto;

/* Bright Ideas — DTO (ReportSubmissionRequest) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.ReportReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Définition de record ReportSubmissionRequest. */
public record ReportSubmissionRequest(
    @NotNull(message = "Choose a reason for your report.") ReportReason reason,
    @Size(max = 1000, message = "Keep details under 1000 characters.") String details
) { }
