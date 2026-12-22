package com.brightideas.dto;

import java.util.List;

/** One page of results, enough to show "page 2 of 5". */
public record AdminPage<T>(List<T> items, int page, int size, long totalItems, int totalPages) { }
