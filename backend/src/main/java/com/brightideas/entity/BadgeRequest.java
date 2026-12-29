package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (BadgeRequest) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/** A member asks for (or is nominated for) a community badge. Staff approve or reject it on the dashboard. */
@Document("badge_requests")
/** Définition de class BadgeRequest. */
public class BadgeRequest {
    @Id
    private String requestId;
    @Indexed private String userId;
    private String badge;
    /** Short text shown to the reviewer, for example "24 ideas shared · 142 Fire received". */
    private String evidence;
    private BadgeRequestStatus status = BadgeRequestStatus.PENDING;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
    private String reviewerId;

    protected BadgeRequest() {}
    public BadgeRequest(String userId, String badge, String evidence, LocalDateTime submittedAt) {
        this.userId = userId; this.badge = badge; this.evidence = evidence; this.submittedAt = submittedAt;
    }
    /** Méthode decide : exécute cette opération métier. */
    public void decide(BadgeRequestStatus status, String reviewerId) {
        this.status = status; this.reviewerId = reviewerId; this.reviewedAt = LocalDateTime.now();
    }
    public void reopen() { this.status = BadgeRequestStatus.PENDING; this.reviewerId = null; this.reviewedAt = null; }
    public String getRequestId() { return requestId; }
    public String getUserId() { return userId; }
    public String getBadge() { return badge; }
    public String getEvidence() { return evidence; }
    public BadgeRequestStatus getStatus() { return status; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public String getReviewerId() { return reviewerId; }
}
