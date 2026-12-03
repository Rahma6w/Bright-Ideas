package com.brightideas.dto;

import java.util.List;

/** Public profile: { id, name, avatar, bio, reputation } as in the frontend, plus badges. */
public record UserResponse(String id, String name, String avatar, String bio, long reputation, List<BadgeResponse> badges) {}
