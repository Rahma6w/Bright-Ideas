package com.brightideas.dto;

/* Bright Ideas — DTO (BadgeQueue) définissant le contrat d'échange JSON de l'API REST. */
import java.util.List;

/** Every badge request, newest first, with the number in each state. */
public record BadgeQueue(List<BadgeRequestResponse> items, int pending, int approved, int rejected) { }
