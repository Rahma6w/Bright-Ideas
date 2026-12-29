package com.brightideas.dto;

/* Bright Ideas — DTO (TeamSummary) définissant le contrat d'échange JSON de l'API REST. */
/** One line of "my teams": the idea being built, its state and its group conversation. */
public record TeamSummary(String postId, String title, String status, String conversationId, int memberCount, boolean owner) { }
