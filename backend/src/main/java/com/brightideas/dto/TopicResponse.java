package com.brightideas.dto;

import com.brightideas.entity.Category;

public record TopicResponse(String topicId, String label, Category category) { }
