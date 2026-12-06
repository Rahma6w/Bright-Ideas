package com.brightideas.dto;

import com.brightideas.entity.*;
import java.time.Instant;
import java.util.List;

/** viewerReaction is null and saved is false for guests. */
public record PostResponse(String postId, String title, String description, Category category,
    Visibility visibility, PostStatus status, List<String> mediaUrls, boolean communityReactionEnabled,
    Instant createdAt, Instant updatedAt, Instant publishedAt, String userId, String authorName,
    UserSummary author, ReactionCounts reactions, long replyCount, ReactionType viewerReaction, boolean saved) {
    public static PostResponse from(Post post, UserSummary author, ReactionCounts reactions, long replyCount, ReactionType viewerReaction, boolean saved) {
        return new PostResponse(post.getPostId(), post.getTitle(), post.getDescription(), post.getCategory(),
            post.getVisibility(), post.getStatus(), List.copyOf(post.getMediaUrls()), post.isCommunityReactionEnabled(),
            Times.instant(post.getCreatedAt()), Times.instant(post.getUpdatedAt()), Times.instant(post.getPublishedAt()),
            post.getUserId(), author.name(), author, reactions, replyCount, viewerReaction, saved);
    }
}
