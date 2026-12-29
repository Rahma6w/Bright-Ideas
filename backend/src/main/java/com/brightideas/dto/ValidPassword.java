package com.brightideas.dto;

/* Bright Ideas — DTO (ValidPassword) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = PasswordValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassword {
    String message() default "Use at least 8 characters, with a letter and a number (72 bytes maximum).";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
