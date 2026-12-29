package com.brightideas.dto;

/* Bright Ideas — DTO (FeedPage) définissant le contrat d'échange JSON de l'API REST. */
import java.util.List;

/** Définition de record FeedPage. */
public record FeedPage(List<PostResponse> items, int total, boolean hasMore) { }
