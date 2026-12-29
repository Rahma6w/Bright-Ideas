package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (AdminAction) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/** One line of the staff history: who did what to which member, idea, report or badge request, and when. */
@Document("admin_actions")
/** Définition de class AdminAction. */
public class AdminAction {
    /** What the staff member did. */
    public enum Type { SUSPEND_MEMBER, REACTIVATE_MEMBER, HIDE_IDEA, RESTORE_IDEA, REPORT_DECISION, BADGE_DECISION }

    @Id private String actionId;
    @Indexed private String adminId;
    @Indexed private Type type;
    /** MEMBER, IDEA, REPORT or BADGE_REQUEST. */
    private String targetType;
    private String targetId;
    /** A short readable description, e.g. "Hid idea: Solar benches". */
    private String summary;
    @Indexed private LocalDateTime createdAt;

    protected AdminAction() {}

    public AdminAction(String adminId, Type type, String targetType, String targetId, String summary) {
        this.adminId = adminId; this.type = type; this.targetType = targetType; this.targetId = targetId;
        this.summary = summary.length() > 200 ? summary.substring(0, 199) + "…" : summary;
        this.createdAt = LocalDateTime.now();
    }

    public String getActionId() { return actionId; }
    public String getAdminId() { return adminId; }
    public Type getType() { return type; }
    public String getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public String getSummary() { return summary; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
