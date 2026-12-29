package com.brightideas.dto;

/* Bright Ideas — DTO (BadgeProgressResponse) définissant le contrat d'échange JSON de l'API REST. */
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
