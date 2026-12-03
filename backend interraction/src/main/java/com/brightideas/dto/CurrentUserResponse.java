package com.brightideas.dto;

import java.util.List;

/** The signed-in user: the public profile plus private fields (email, credits). */
public record CurrentUserResponse(
        String id,
        String email,
        String name,
        String avatar,
        String bio,
        long reputation,
        long credits,
        List<BadgeResponse> badges) {}
