package com.brightideas.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.nio.charset.StandardCharsets;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {
    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        // BCrypt ignores everything after 72 bytes.
        return password != null && password.length() >= 8 && password.getBytes(StandardCharsets.UTF_8).length <= 72
            && password.codePoints().anyMatch(Character::isLetter) && password.codePoints().anyMatch(Character::isDigit);
    }
}
