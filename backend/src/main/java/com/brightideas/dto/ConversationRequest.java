package com.brightideas.dto;

import jakarta.validation.constraints.NotBlank;

public record ConversationRequest(@NotBlank(message = "Choose who to write to.") String userId) { }
