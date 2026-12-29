package com.brightideas.service;

/* Bright Ideas — Service métier (TimeRange) implémentant les règles applicatives et validations. */
/** Rolling windows measured back from now. null means no limit. */
public enum TimeRange {
    TODAY(24L), WEEK(24L * 7), MONTH(24L * 30), ALL(null);
    private final Long hours;
    TimeRange(Long hours) { this.hours = hours; }
    public Long hours() { return hours; }
}
