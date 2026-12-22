package com.brightideas.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** An idea that its author is turning into reality with a team. The team talks in a group conversation. */
@Document("realisations")
public class Realisation {
    public enum Status { IN_PROGRESS, REALISED }

    @Id private String realisationId;
    /** One realisation per idea. */
    @Indexed(unique = true) private String postId;
    private String ownerId;
    private String conversationId;
    private Status status = Status.IN_PROGRESS;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    protected Realisation() {}

    public Realisation(String postId, String ownerId, String conversationId) {
        this.postId = postId; this.ownerId = ownerId; this.conversationId = conversationId;
        this.startedAt = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
    }

    public void complete() { this.status = Status.REALISED; this.completedAt = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS); }

    public String getRealisationId() { return realisationId; }
    public String getPostId() { return postId; }
    public String getOwnerId() { return ownerId; }
    public String getConversationId() { return conversationId; }
    public Status getStatus() { return status; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}
