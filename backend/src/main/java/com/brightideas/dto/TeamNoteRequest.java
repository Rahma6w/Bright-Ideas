package com.brightideas.dto;

import jakarta.validation.constraints.Size;

public record TeamNoteRequest(@Size(max = 20000, message = "The notes are too long.") String content) { }
