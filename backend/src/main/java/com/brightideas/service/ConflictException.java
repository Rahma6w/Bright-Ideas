package com.brightideas.service;

/* Bright Ideas — Service métier (ConflictException) implémentant les règles applicatives et validations. */
/** A value that must be unique is already taken (HTTP 409). */
public class ConflictException extends RuntimeException {
    private final String field;
    public ConflictException(String field, String message) { super(message); this.field = field; }
    public String getField() { return field; }
}
