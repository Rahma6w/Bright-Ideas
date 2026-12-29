package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (Report) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/** A member flags an idea, a reply or a profile for staff to look at. */
@Document("reports")
/** Définition de class Report. */
public class Report {
    @Id
    private String reportId;
    private ReportTarget targetType;
    @Indexed private String targetId;
    private String reason;
    /** Optional free text from the reporter (up to 1000 characters). */
    private String details;
    private String reporterId;
    private ReportStatus status = ReportStatus.OPEN;
    private String reviewerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    protected Report() {}
    public Report(ReportTarget targetType, String targetId, String reason, String reporterId, LocalDateTime createdAt) {
        this(targetType, targetId, reason, null, reporterId, createdAt);
    }
    public Report(ReportTarget targetType, String targetId, String reason, String details, String reporterId, LocalDateTime createdAt) {
        this.details = details; this.targetType = targetType; this.targetId = targetId; this.reason = reason; this.reporterId = reporterId;
        this.createdAt = createdAt; this.updatedAt = createdAt;
    }
    /** A staff member takes it (IN_REVIEW) or closes it (RESOLVED). OPEN puts it back in the queue. */
    public void update(ReportStatus status, String reviewerId) {
        this.status = status; this.reviewerId = status == ReportStatus.OPEN ? null : reviewerId; this.updatedAt = LocalDateTime.now();
    }
    /** Used by the demo data to give a report a past review time. */
    public void reviewedAt(ReportStatus status, String reviewerId, LocalDateTime time) {
        this.status = status; this.reviewerId = reviewerId; this.updatedAt = time;
    }
    public String getReportId() { return reportId; }
    public ReportTarget getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public String getReason() { return reason; }
    public String getDetails() { return details; }
    public String getReporterId() { return reporterId; }
    public ReportStatus getStatus() { return status; }
    public String getReviewerId() { return reviewerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
