package com.brightideas.dto;

/** One line of "my teams": the idea being built, its state and its group conversation. */
public record TeamSummary(String postId, String title, String status, String conversationId, int memberCount, boolean owner) { }
