package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (Reaction) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/** At most one reaction per user and idea: the id is built from both. */
@Document("reactions")
/** Définition de class Reaction. */
public class Reaction {
    @Id
    private String reactionId;
    @Indexed private String postId;
    @Indexed private String userId;
    private ReactionType type;
    private LocalDateTime createdAt;

    protected Reaction() {}
    public Reaction(String postId, String userId, ReactionType type) {
        this.reactionId = idOf(postId, userId); this.postId = postId; this.userId = userId; this.type = type; this.createdAt = LocalDateTime.now();
    }
    public static String idOf(String postId, String userId) { return postId + ":" + userId; }
    public String getReactionId() { return reactionId; }
    public String getPostId() { return postId; }
    public String getUserId() { return userId; }
    public ReactionType getType() { return type; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
