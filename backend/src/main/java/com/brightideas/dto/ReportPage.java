package com.brightideas.dto;

/* Bright Ideas — DTO (ReportPage) définissant le contrat d'échange JSON de l'API REST. */
import java.util.List;

/** Définition de record ReportPage. */
public record ReportPage(List<ReportResponse> items, int total, int page, int size) { }
