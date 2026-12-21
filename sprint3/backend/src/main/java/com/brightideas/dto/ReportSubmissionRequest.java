package com.brightideas.dto;

import com.brightideas.entity.ReportReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReportSubmissionRequest(
    @NotNull(message = "Choose a reason for your report.") ReportReason reason,
    @Size(max = 1000, message = "Keep details under 1000 characters.") String details
) { }
