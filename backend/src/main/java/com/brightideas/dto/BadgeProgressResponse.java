package com.brightideas.dto;

public record BadgeProgressResponse(
    String id,
    String name,
    String description,
    String category,
    int progress,
    int target,
    boolean earned,
    boolean displayed
) {}
