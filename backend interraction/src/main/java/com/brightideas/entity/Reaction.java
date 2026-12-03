package com.brightideas.entity;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/** One reaction per user and idea: the unique index enforces "at most one active reaction". */
@Document(collection = "reactions")
@CompoundIndex(name = "idea_user", def = "{'ideaId': 1, 'userId': 1}", unique = true)
public class Reaction {

    @Id
    private String id;

    private String ideaId;
    private String userId;
    private ReactionType type;
    private Instant createdAt = Instant.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIdeaId() { return ideaId; }
    public void setIdeaId(String ideaId) { this.ideaId = ideaId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public ReactionType getType() { return type; }
    public void setType(ReactionType type) { this.type = type; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
