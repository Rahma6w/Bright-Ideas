package com.brightideas.mapper;

import com.brightideas.dto.BadgeResponse;
import com.brightideas.dto.CurrentUserResponse;
import com.brightideas.dto.UserResponse;
import com.brightideas.entity.User;
import java.util.List;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(), user.getName(), user.getAvatar(), user.getBio(), user.getReputation(), badges(user));
    }

    public static CurrentUserResponse toCurrent(User user) {
        return new CurrentUserResponse(
                user.getId(), user.getEmail(), user.getName(), user.getAvatar(), user.getBio(),
                user.getReputation(), user.getCredits(), badges(user));
    }

    private static List<BadgeResponse> badges(User user) {
        return user.getBadges().stream()
                .sorted()
                .map(badge -> new BadgeResponse(badge.id(), badge.label(), badge.description()))
                .toList();
    }
}
