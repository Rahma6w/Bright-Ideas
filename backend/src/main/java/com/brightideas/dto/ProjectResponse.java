package com.brightideas.dto;

import com.brightideas.entity.Project;
import com.brightideas.entity.ProjectType;
import java.time.Instant;

public record ProjectResponse(String projectId, String title, String description, ProjectType type, String imageUrl,
    String fieldNotesLabel, String fileInfo, String userId, Instant createdAt) {
    public static ProjectResponse from(Project project) {
        return new ProjectResponse(project.getProjectId(), project.getTitle(), project.getDescription(), project.getType(), project.getImageUrl(),
            project.getFieldNotesLabel(), project.getFileInfo(), project.getUserId(), Times.instant(project.getCreatedAt()));
    }
}
