package com.brightideas.dto;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Entities keep LocalDateTime; the API sends instants so the browser reads them correctly. */
public final class Times {
    private Times() {}
    public static Instant instant(LocalDateTime time) { return time == null ? null : time.atZone(ZoneId.systemDefault()).toInstant(); }
}
