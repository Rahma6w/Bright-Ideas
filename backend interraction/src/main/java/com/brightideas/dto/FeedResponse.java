package com.brightideas.dto;

import java.util.List;

public record FeedResponse(List<IdeaResponse> items, long total, boolean hasMore) {}
