package com.brightideas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequest(@NotBlank(message = "Write something first.") @Size(max = 1000, message = "Keep replies under 1000 characters.") String body) { }
