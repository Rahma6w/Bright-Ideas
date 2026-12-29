package com.brightideas.dto;

/* Bright Ideas — DTO (PasswordValidator) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.nio.charset.StandardCharsets;

/** Définition de class PasswordValidator. */
public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {
    @Override
    /** Méthode isValid : exécute cette opération métier. */
    public boolean isValid(String password, ConstraintValidatorContext context) {
        // BCrypt ignores everything after 72 bytes.
        return password != null && password.length() >= 8 && password.getBytes(StandardCharsets.UTF_8).length <= 72
            && password.codePoints().anyMatch(Character::isLetter) && password.codePoints().anyMatch(Character::isDigit);
    }
}
