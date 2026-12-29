package com.brightideas.dto;

/* Bright Ideas — DTO (TopicResponse) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Category;

/** Définition de record TopicResponse. */
public record TopicResponse(String topicId, String label, Category category) { }
