package com.brightideas.dto;

/* Bright Ideas — DTO (ReportResponse) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Report;
import com.brightideas.entity.ReportStatus;
import com.brightideas.entity.ReportTarget;
import java.time.Instant;

/** itemLabel is what staff see ("Idea #a1b2c3"); targetTitle is the idea title or the start of the reply. */
public record ReportResponse(String reportId, ReportTarget targetType, String targetId, String itemLabel, String targetTitle,
                             String reason, String details, String reporterName, String reviewerName, Instant createdAt, Instant updatedAt, ReportStatus status) {
    /** Méthode from : exécute cette opération métier. */
    public static ReportResponse from(Report report, String itemLabel, String targetTitle, String reporterName, String reviewerName) {
        return new ReportResponse(report.getReportId(), report.getTargetType(), report.getTargetId(), itemLabel, targetTitle,
            report.getReason(), report.getDetails(), reporterName, reviewerName, Times.instant(report.getCreatedAt()), Times.instant(report.getUpdatedAt()), report.getStatus());
    }
}
