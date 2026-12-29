package com.brightideas.dto;

/* Bright Ideas — DTO (RealisationResponse) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Realisation;
import java.time.Instant;

/** {@code conversationId} is the team's group conversation; {@code status} is IN_PROGRESS or REALISED. */
public record RealisationResponse(String postId, String conversationId, String status, Instant startedAt, Instant completedAt) {
    /** Méthode from : exécute cette opération métier. */
    public static RealisationResponse from(Realisation realisation) {
        return new RealisationResponse(realisation.getPostId(), realisation.getConversationId(), realisation.getStatus().name(),
            Times.instant(realisation.getStartedAt()), Times.instant(realisation.getCompletedAt()));
    }
}
