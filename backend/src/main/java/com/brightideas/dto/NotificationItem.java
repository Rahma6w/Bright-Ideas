package com.brightideas.dto;

import com.brightideas.entity.Notification;
import java.time.Instant;

public record NotificationItem(String notificationId, String type, String text, String actorName, String postId, boolean read, Instant createdAt) {
    public static NotificationItem from(Notification n) {
        return new NotificationItem(n.getNotificationId(), n.getType(), n.getText(), n.getActorName(), n.getPostId(), n.isRead(), Times.instant(n.getCreatedAt()));
    }
}
