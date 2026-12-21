package com.brightideas.dto;

import com.brightideas.entity.User;
import java.time.Instant;
import java.util.List;

/** Public profile page. */
public record ProfileResponse(String userId, String name, String username, String bio, String location, String avatarUrl,
    List<String> badges, int reputation, long postCount, long commentCount, long supportingCount, Instant createdAt) {
    public static ProfileResponse from(User user, long postCount, long commentCount, long supportingCount) {
        return new ProfileResponse(user.getUserId(), user.getName(), user.getUsername(), user.getBio(), user.getLocation(), user.getAvatarUrl(),
            List.copyOf(user.getBadges()), user.getReputation(), postCount, commentCount, supportingCount, Times.instant(user.getCreatedAt()));
    }
}
