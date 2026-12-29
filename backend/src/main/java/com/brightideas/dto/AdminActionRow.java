package com.brightideas.dto;

/* Bright Ideas — DTO (AdminActionRow) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.AdminAction;
import java.time.Instant;

/** Définition de record AdminActionRow. */
public record AdminActionRow(String actionId, String type, String targetType, String targetId, String summary, String adminName, Instant createdAt) {
    /** Méthode from : exécute cette opération métier. */
    public static AdminActionRow from(AdminAction action, String adminName) {
        return new AdminActionRow(action.getActionId(), action.getType().name(), action.getTargetType(), action.getTargetId(), action.getSummary(),
            adminName, Times.instant(action.getCreatedAt()));
    }
}
