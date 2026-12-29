package com.brightideas.dto;

/* Bright Ideas — DTO (AuthResponse) définissant le contrat d'échange JSON de l'API REST. */
public record AuthResponse(String token, UserResponse user) { }
