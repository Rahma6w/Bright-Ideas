package com.brightideas.dto;

/* Bright Ideas — DTO (AdminPage) définissant le contrat d'échange JSON de l'API REST. */
import java.util.List;

/** One page of results, enough to show "page 2 of 5". */
public record AdminPage<T>(List<T> items, int page, int size, long totalItems, int totalPages) { }
