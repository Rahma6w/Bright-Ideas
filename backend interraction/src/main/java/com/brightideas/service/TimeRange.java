package com.brightideas.service;

import com.brightideas.exception.BadRequestException;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;

/** Rolling windows measured back from "now". ALL has no limit. */
public enum TimeRange {
    TODAY("today", Duration.ofHours(24)),
    WEEK("week", Duration.ofDays(7)),
    MONTH("month", Duration.ofDays(30)),
    ALL("all", null);

    private final String id;
    private final Duration window;

    TimeRange(String id, Duration window) {
        this.id = id;
        this.window = window;
    }

    /** Oldest publication date accepted, or null when there is no limit. */
    public Instant since(Instant now) {
        return window == null ? null : now.minus(window);
    }

    public static TimeRange fromId(String id) {
        return Arrays.stream(values())
                .filter(range -> range.id.equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Unknown time range: " + id + " (use today, week, month or all)."));
    }
}
