package com.brightideas.dto;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Entities keep LocalDateTime; the API sends instants so the browser reads them correctly. */
final class Times {
    private Times() {}
    static Instant instant(LocalDateTime time) { return time == null ? null : time.atZone(ZoneId.systemDefault()).toInstant(); }
}
