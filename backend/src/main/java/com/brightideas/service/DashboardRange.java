package com.brightideas.service;

/* Bright Ideas — Service métier (DashboardRange) implémentant les règles applicatives et validations. */
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** The date range selector of the staff dashboard. */
enum DashboardRange {
    D30("30d"), D90("90d"), YTD("ytd");

    private final String id;
    DashboardRange(String id) { this.id = id; }
    String id() { return id; }

    static DashboardRange parse(String value) {
        for (DashboardRange range : values()) {
            if (range.id.equalsIgnoreCase(value)) return range;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose 30d, 90d or ytd.");
    }
}
