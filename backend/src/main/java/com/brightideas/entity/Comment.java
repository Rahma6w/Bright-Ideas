package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (Comment) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document("comments")
/** Définition de class Comment. */
public class Comment {
    @Id
    private String commentId;
    @Indexed private String postId;
    @Indexed private String userId;
    private String body;
    private LocalDateTime createdAt;
    private boolean warmWelcome;

    protected Comment() {}
    public Comment(String postId, String userId, String body) {
        this(postId, userId, body, false);
    }
    public Comment(String postId, String userId, String body, boolean warmWelcome) {
        this.postId = postId; this.userId = userId; this.body = body; this.createdAt = LocalDateTime.now();
        this.warmWelcome = warmWelcome;
    }
    public void backdate(LocalDateTime time) { this.createdAt = time; }
    public String getCommentId() { return commentId; }
    public String getPostId() { return postId; }
    public String getUserId() { return userId; }
    public String getBody() { return body; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isWarmWelcome() { return warmWelcome; }
}
