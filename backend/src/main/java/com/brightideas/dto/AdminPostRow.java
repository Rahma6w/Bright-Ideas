package com.brightideas.dto;

/* Bright Ideas — DTO (AdminPostRow) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Post;
import com.brightideas.entity.PostStatus;
import java.time.Instant;

/** An idea as staff see it in the moderation list. */
public record AdminPostRow(String postId, String title, String excerpt, String category, String visibility, PostStatus status,
                           String authorId, String authorName, Instant createdAt) {
    /** Méthode from : exécute cette opération métier. */
    public static AdminPostRow from(Post post, String authorName) {
        String text = post.getDescription() == null ? "" : post.getDescription().replaceAll("\\s+", " ");
        return new AdminPostRow(post.getPostId(), post.getTitle(), text.length() <= 140 ? text : text.substring(0, 139) + "…",
            post.getCategory().name(), post.getVisibility().name(), post.getStatus(), post.getUserId(), authorName, Times.instant(post.getCreatedAt()));
    }
}
