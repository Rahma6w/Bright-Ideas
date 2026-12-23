package com.brightideas.dto;

import java.time.Instant;

/** One person in a "who liked this" or "who sent a gift" list. label = the reaction or the gift they gave. */
public record PersonRow(UserSummary user, String label, String note, Instant at) {}
