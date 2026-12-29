package com.brightideas.dto;

/* Bright Ideas — DTO (MessageRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Définition de record MessageRequest. */
public record MessageRequest(@NotBlank(message = "Write a message first.") @Size(max = 2000, message = "A message can have 2000 characters at most.") String body) { }
