package com.brightideas.dto;

import com.brightideas.entity.Category;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateIdeaRequest(
        @NotBlank @Size(max = 140) String title,
        @NotBlank @Size(max = 1000) String description,
        @NotNull Category category,
        @Valid MediaRequest media) {}
