package com.brightideas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
    @NotBlank(message = "The reset token is missing.") @Size(max = 100, message = "The reset token is invalid.") String token,
    @ValidPassword String password
) { }
