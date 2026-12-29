package com.brightideas.dto;

/* Bright Ideas — DTO (ApiError) définissant le contrat d'échange JSON de l'API REST. */
import java.util.Map;

/** Body of every error response. "errors" maps a field name to its message. */
public record ApiError(String message, Map<String, String> errors) { }
