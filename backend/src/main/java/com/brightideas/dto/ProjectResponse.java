package com.brightideas.dto;

/* Bright Ideas — DTO (ProjectResponse) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Project;
import com.brightideas.entity.ProjectType;
import java.time.Instant;

/** Définition de record ProjectResponse. */
public record ProjectResponse(String projectId, String title, String description, ProjectType type, String imageUrl,
    String fieldNotesLabel, String fileInfo, String userId, Instant createdAt) {
    /** Méthode from : exécute cette opération métier. */
    public static ProjectResponse from(Project project) {
        return new ProjectResponse(project.getProjectId(), project.getTitle(), project.getDescription(), project.getType(), project.getImageUrl(),
            project.getFieldNotesLabel(), project.getFileInfo(), project.getUserId(), Times.instant(project.getCreatedAt()));
    }
}
