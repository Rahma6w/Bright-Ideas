package com.brightideas.dto;

import com.brightideas.entity.Category;
import com.brightideas.entity.Media;
import com.brightideas.entity.ReactionType;
import java.time.Instant;

/**
 * Idea shape of the frontend: { id, author, category, createdAt, title, description, media, reactions, replyCount }.
 * Extra fields for the signed-in viewer: myReaction ("fire" | "ice" | null) and saved.
 * The counts INCLUDE the viewer's own reaction.
 */
public record IdeaResponse(
        String id,
        UserResponse author,
        Category category,
        Instant createdAt,
        String title,
        String description,
        Media media,
        ReactionCounts reactions,
        long replyCount,
        ReactionType myReaction,
        boolean saved) {}
