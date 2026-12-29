package com.brightideas.dto;

/* Bright Ideas — DTO (NotificationItem) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Notification;
import java.time.Instant;

/** Définition de record NotificationItem. */
public record NotificationItem(String notificationId, String type, String text, String actorName, String postId, boolean read, Instant createdAt) {
    /** Méthode from : exécute cette opération métier. */
    public static NotificationItem from(Notification n) {
        return new NotificationItem(n.getNotificationId(), n.getType(), n.getText(), n.getActorName(), n.getPostId(), n.isRead(), Times.instant(n.getCreatedAt()));
    }
}
