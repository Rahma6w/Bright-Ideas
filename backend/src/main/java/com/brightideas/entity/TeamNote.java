package com.brightideas.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** The team's shared notes: one text per team, the last save wins. The id is the idea's id. */
@Document("team_notes")
public class TeamNote {
    @Id private String postId;
    private String content = "";
    private String updatedBy;
    private LocalDateTime updatedAt = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);

    protected TeamNote() {}
    public TeamNote(String postId) { this.postId = postId; }

    public void write(String content, String userId) {
        this.content = content; this.updatedBy = userId; this.updatedAt = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
    }

    public String getPostId() { return postId; }
    public String getContent() { return content; }
    public String getUpdatedBy() { return updatedBy; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
