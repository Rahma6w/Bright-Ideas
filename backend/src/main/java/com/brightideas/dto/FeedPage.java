package com.brightideas.dto;

import java.util.List;

public record FeedPage(List<PostResponse> items, int total, boolean hasMore) { }
