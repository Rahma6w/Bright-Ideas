package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (SavedPost) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document("saved_posts")
/** Définition de class SavedPost. */
public class SavedPost {
    @Id
    private String savedPostId;
    @Indexed private String userId;
    private String postId;
    private LocalDateTime savedAt;

    protected SavedPost() {}
    public SavedPost(String userId, String postId) {
        this.savedPostId = idOf(userId, postId); this.userId = userId; this.postId = postId; this.savedAt = LocalDateTime.now();
    }
    public static String idOf(String userId, String postId) { return userId + ":" + postId; }
    public String getSavedPostId() { return savedPostId; }
    public String getUserId() { return userId; }
    public String getPostId() { return postId; }
    public LocalDateTime getSavedAt() { return savedAt; }
}
