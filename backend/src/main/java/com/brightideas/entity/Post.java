package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (Post) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document("posts")
/** Définition de class Post. */
public class Post {
    @Id
    private String postId;
    private String title;
    private String description;
    private Category category;
    private Visibility visibility;
    @Indexed private PostStatus status;
    private List<String> mediaUrls = new ArrayList<>();
    private boolean communityReactionEnabled = true;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    /** First time the idea became ACTIVE; null while it has only been a draft. */
    private LocalDateTime publishedAt;
    @Indexed private String userId;

    protected Post() {}
    public Post(String title, String description, Category category, Visibility visibility, PostStatus status, List<String> mediaUrls, boolean communityReactionEnabled, String userId) {
        this.title = title; this.description = description; this.category = category; this.visibility = visibility;
        this.status = status; this.mediaUrls = mediaUrls == null ? new ArrayList<>() : new ArrayList<>(mediaUrls);
        this.communityReactionEnabled = communityReactionEnabled; this.userId = userId;
        this.createdAt = LocalDateTime.now(); this.updatedAt = this.createdAt;
        if (status == PostStatus.ACTIVE) this.publishedAt = this.createdAt;
    }
    /** Méthode update : exécute cette opération métier. */
    public void update(String title, String description, Category category, Visibility visibility, PostStatus status, List<String> mediaUrls, boolean communityReactionEnabled) {
        this.title = title; this.description = description; this.category = category; this.visibility = visibility;
        this.status = status; this.mediaUrls = mediaUrls == null ? new ArrayList<>() : new ArrayList<>(mediaUrls);
        this.communityReactionEnabled = communityReactionEnabled; this.updatedAt = LocalDateTime.now();
        if (status == PostStatus.ACTIVE && publishedAt == null) this.publishedAt = this.updatedAt;
    }
    /** Méthode publish : exécute cette opération métier. */
    public void publish() {
        if (status == PostStatus.DELETED) throw new IllegalStateException("Deleted ideas cannot be published.");
        this.status = PostStatus.ACTIVE; this.updatedAt = LocalDateTime.now();
        if (publishedAt == null) this.publishedAt = this.updatedAt;
    }
    public void delete() { this.status = PostStatus.DELETED; this.updatedAt = LocalDateTime.now(); }
    /** Used by the demo data so that ideas have a realistic age. */
    public void backdate(LocalDateTime time) { this.createdAt = time; this.updatedAt = time; if (publishedAt != null) this.publishedAt = time; }
    public String getPostId() { return postId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public Visibility getVisibility() { return visibility; }
    public PostStatus getStatus() { return status; }
    public List<String> getMediaUrls() { return mediaUrls; }
    public boolean isCommunityReactionEnabled() { return communityReactionEnabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public String getUserId() { return userId; }
}
