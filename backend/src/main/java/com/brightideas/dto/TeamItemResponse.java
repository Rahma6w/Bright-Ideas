package com.brightideas.dto;

/* Bright Ideas — DTO (TeamItemResponse) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.TeamItem;
import java.time.Instant;

/** Définition de record TeamItemResponse. */
public record TeamItemResponse(String itemId, String kind, String text, String color, int x, int y, String column, String createdBy, Instant createdAt) {
    /** Méthode from : exécute cette opération métier. */
    public static TeamItemResponse from(TeamItem item) {
        return new TeamItemResponse(item.getItemId(), item.getKind(), item.getText(), item.getColor(), item.getX(), item.getY(),
            item.getColumn(), item.getCreatedBy(), Times.instant(item.getCreatedAt()));
    }
}
