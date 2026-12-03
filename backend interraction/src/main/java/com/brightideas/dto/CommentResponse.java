package com.brightideas.dto;

import java.time.Instant;

/** Comment shape of the frontend: { id, ideaId, author, body, createdAt }. */
public record CommentResponse(String id, String ideaId, UserResponse author, String body, Instant createdAt) {}
