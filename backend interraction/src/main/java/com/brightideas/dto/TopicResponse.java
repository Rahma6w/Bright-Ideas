package com.brightideas.dto;

import com.brightideas.entity.Category;

public record TopicResponse(String id, String label, Category category) {}
