package com.brightideas.dto;

/* Bright Ideas — DTO (ProjectRequest) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.ProjectType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Définition de record ProjectRequest. */
public record ProjectRequest(
    @NotBlank(message = "Give it a title.") @Size(max = 120) String title,
    @NotBlank(message = "Add a short description.") @Size(max = 300) String description,
    @NotNull ProjectType type,
    @Size(max = 500) String imageUrl,
    @Size(max = 60) String fieldNotesLabel,
    @Size(max = 80) String fileInfo
) { }
