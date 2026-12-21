package com.brightideas.dto;

import com.brightideas.entity.ReactionType;
import jakarta.validation.constraints.NotNull;

public record ReactionRequest(@NotNull ReactionType type) { }
