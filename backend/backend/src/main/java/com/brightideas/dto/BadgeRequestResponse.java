package com.brightideas.dto;

import com.brightideas.entity.BadgeRequest;
import com.brightideas.entity.BadgeRequestStatus;
import java.time.Instant;

public record BadgeRequestResponse(String requestId, UserSummary user, String badge, String evidence, BadgeRequestStatus status,
                                   Instant submittedAt, Instant reviewedAt, String reviewerName) {
    public static BadgeRequestResponse from(BadgeRequest request, UserSummary user, String reviewerName) {
        return new BadgeRequestResponse(request.getRequestId(), user, request.getBadge(), request.getEvidence(), request.getStatus(),
            Times.instant(request.getSubmittedAt()), Times.instant(request.getReviewedAt()), reviewerName);
    }
}
