package com.brightideas.dto;

import com.brightideas.entity.User;

/** What other people see next to an idea or a reply. */
public record UserSummary(String userId, String name, String username, String avatarUrl, String bio, int reputation) {
    public static UserSummary from(User user) {
        return new UserSummary(user.getUserId(), user.getName(), user.getUsername(), user.getAvatarUrl(), user.getBio(), user.getReputation());
    }
}
