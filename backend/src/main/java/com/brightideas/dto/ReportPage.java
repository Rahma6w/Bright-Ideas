package com.brightideas.dto;

import java.util.List;

public record ReportPage(List<ReportResponse> items, int total, int page, int size) { }
