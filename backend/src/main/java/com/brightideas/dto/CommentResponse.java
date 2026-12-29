package com.brightideas.dto;

/* Bright Ideas — DTO (CommentResponse) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Comment;
import java.time.Instant;

/** Définition de record CommentResponse. */
public record CommentResponse(String commentId, String postId, String postTitle, String body, Instant createdAt, UserSummary author) {
    /** Méthode from : exécute cette opération métier. */
    public static CommentResponse from(Comment comment, String postTitle, UserSummary author) {
        return new CommentResponse(comment.getCommentId(), comment.getPostId(), postTitle, comment.getBody(), Times.instant(comment.getCreatedAt()), author);
    }
}
