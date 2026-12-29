package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (Project) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/** An item "on the workbench" of a profile. */
@Document("projects")
/** Définition de class Project. */
public class Project {
    @Id
    private String projectId;
    private String title;
    private String description;
    private ProjectType type;
    private String imageUrl;
    private String fieldNotesLabel;
    private String fileInfo;
    @Indexed private String userId;
    private LocalDateTime createdAt;

    protected Project() {}
    public Project(String title, String description, ProjectType type, String imageUrl, String fieldNotesLabel, String fileInfo, String userId) {
        this.title = title; this.description = description; this.type = type; this.imageUrl = imageUrl;
        this.fieldNotesLabel = fieldNotesLabel; this.fileInfo = fileInfo; this.userId = userId; this.createdAt = LocalDateTime.now();
    }
    public String getProjectId() { return projectId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public ProjectType getType() { return type; }
    public String getImageUrl() { return imageUrl; }
    public String getFieldNotesLabel() { return fieldNotesLabel; }
    public String getFileInfo() { return fileInfo; }
    public String getUserId() { return userId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
