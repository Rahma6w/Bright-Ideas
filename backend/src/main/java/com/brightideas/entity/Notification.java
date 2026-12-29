package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (Notification) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.UUID;

/** One line of a member's notification list: someone liked, replied, sent a gift, invited them to a team... */
@Document("notifications")
/** Définition de class Notification. */
public class Notification {
    @Id private String notificationId = UUID.randomUUID().toString();
    @Indexed private String userId;       // who gets it
    private String actorId;               // who caused it (null for the system)
    private String actorName;
    private String type;                  // LIKE, COMMENT, GIFT, TEAM, BADGE, MODERATION
    private String text;
    private String postId;                // where to go when it is tapped (may be null)
    private boolean read;
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Notification() {}
    public Notification(String userId, String actorId, String actorName, String type, String text, String postId) {
        this.userId = userId; this.actorId = actorId; this.actorName = actorName; this.type = type; this.text = text; this.postId = postId;
    }
    public String getNotificationId() { return notificationId; }
    public String getUserId() { return userId; }
    public String getActorId() { return actorId; }
    public String getActorName() { return actorName; }
    public String getType() { return type; }
    public String getText() { return text; }
    public String getPostId() { return postId; }
    public boolean isRead() { return read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
