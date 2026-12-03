package com.brightideas.mapper;

import com.brightideas.dto.IdeaResponse;
import com.brightideas.dto.ReactionCounts;
import com.brightideas.dto.UserResponse;
import com.brightideas.entity.Idea;
import com.brightideas.entity.ReactionType;
import java.util.List;

public final class IdeaMapper {

    private IdeaMapper() {
    }

    /** "author" may be null when the account no longer exists: the stored name is used then. */
    public static IdeaResponse toResponse(Idea idea, UserResponse author, ReactionType myReaction, boolean saved) {
        UserResponse shownAuthor = author != null
                ? author
                : new UserResponse(idea.getAuthorId(), idea.getAuthorName(), null, null, 0, List.of());
        return new IdeaResponse(
                idea.getId(),
                shownAuthor,
                idea.getCategory(),
                idea.getCreatedAt(),
                idea.getTitle(),
                idea.getDescription(),
                idea.getMedia(),
                new ReactionCounts(idea.getFireCount(), idea.getIceCount()),
                idea.getReplyCount(),
                myReaction,
                saved);
    }
}
