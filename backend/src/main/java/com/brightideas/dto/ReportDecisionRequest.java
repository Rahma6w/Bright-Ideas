package com.brightideas.dto;

import com.brightideas.entity.ReportStatus;
import jakarta.validation.constraints.NotNull;

public record ReportDecisionRequest(@NotNull(message = "Choose a status.") ReportStatus status) { }
