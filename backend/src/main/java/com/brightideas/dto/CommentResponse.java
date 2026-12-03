package com.brightideas.dto;

import com.brightideas.entity.Comment;
import java.time.Instant;

public record CommentResponse(String commentId, String postId, String postTitle, String body, Instant createdAt, UserSummary author) {
    public static CommentResponse from(Comment comment, String postTitle, UserSummary author) {
        return new CommentResponse(comment.getCommentId(), comment.getPostId(), postTitle, comment.getBody(), Times.instant(comment.getCreatedAt()), author);
    }
}
