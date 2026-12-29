package com.brightideas.dto;

/* Bright Ideas — DTO (TeamNoteRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.Size;

/** Définition de record TeamNoteRequest. */
public record TeamNoteRequest(@Size(max = 20000, message = "The notes are too long.") String content) { }
