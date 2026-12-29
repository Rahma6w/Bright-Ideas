package com.brightideas.dto;

/* Bright Ideas — DTO (BadgeRequestResponse) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.BadgeRequest;
import com.brightideas.entity.BadgeRequestStatus;
import java.time.Instant;

/** Définition de record BadgeRequestResponse. */
public record BadgeRequestResponse(String requestId, UserSummary user, String badge, String evidence, BadgeRequestStatus status,
                                   Instant submittedAt, Instant reviewedAt, String reviewerName) {
    /** Méthode from : exécute cette opération métier. */
    public static BadgeRequestResponse from(BadgeRequest request, UserSummary user, String reviewerName) {
        return new BadgeRequestResponse(request.getRequestId(), user, request.getBadge(), request.getEvidence(), request.getStatus(),
            Times.instant(request.getSubmittedAt()), Times.instant(request.getReviewedAt()), reviewerName);
    }
}
