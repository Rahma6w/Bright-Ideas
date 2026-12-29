package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (TeamItem) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/** One thing on a team's shared space: a sticky note on the whiteboard (STICKY) or a card on the task board (TASK). */
@Document("team_items")
/** Définition de class TeamItem. */
public class TeamItem {
    @Id private String itemId = UUID.randomUUID().toString();
    /** The idea the team is building: the team space is identified by its post. */
    @Indexed private String postId;
    private String kind;          // STICKY or TASK
    private String text;
    private String color;         // sticky notes only, e.g. "#fff0ab"
    private int x;                // sticky notes only: position on the whiteboard
    private int y;
    private String column = "TODO"; // tasks only: TODO, DOING or DONE
    private String createdBy;
    private LocalDateTime createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);

    protected TeamItem() {}
    public TeamItem(String postId, String kind, String text, String color, int x, int y, String column, String createdBy) {
        this.postId = postId; this.kind = kind; this.text = text; this.color = color; this.x = x; this.y = y;
        if (column != null) this.column = column;
        this.createdBy = createdBy;
    }

    /** Méthode edit : exécute cette opération métier. */
    public void edit(String text, String color, Integer x, Integer y, String column) {
        if (text != null) this.text = text;
        if (color != null) this.color = color;
        if (x != null) this.x = x;
        if (y != null) this.y = y;
        if (column != null) this.column = column;
    }

    public String getItemId() { return itemId; }
    public String getPostId() { return postId; }
    public String getKind() { return kind; }
    public String getText() { return text; }
    public String getColor() { return color; }
    public int getX() { return x; }
    public int getY() { return y; }
    public String getColumn() { return column; }
    public String getCreatedBy() { return createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
