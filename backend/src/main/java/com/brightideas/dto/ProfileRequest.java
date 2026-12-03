package com.brightideas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
    @NotBlank(message = "Enter your name.") @Size(min = 2, max = 80, message = "Use between 2 and 80 characters.") String name,
    @Size(max = 500, message = "Keep your bio under 500 characters.") String bio,
    @Size(max = 80, message = "Keep your location under 80 characters.") String location,
    @Size(max = 500) String avatarUrl
) { }
