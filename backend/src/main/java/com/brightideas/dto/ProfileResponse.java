package com.brightideas.dto;

import com.brightideas.entity.User;
import java.time.Instant;
import java.util.List;

/** Public profile page. */
public record ProfileResponse(String userId, String name, String username, String bio, String location, String avatarUrl,
    List<String> badges, int reputation, long postCount, long commentCount, long supportingCount, long likesReceived, Instant createdAt) {
    public static ProfileResponse from(User user, long postCount, long commentCount, long supportingCount, long likesReceived) {
        return new ProfileResponse(user.getUserId(), user.getName(), user.getUsername(), user.getBio(), user.getLocation(), user.getAvatarUrl(),
            user.shownBadges(), user.getReputation(), postCount, commentCount, supportingCount, likesReceived, Times.instant(user.getCreatedAt()));
    }
}
