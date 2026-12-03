package com.brightideas.dto;

/** Result of giving a spark: the sender's balance after the gift. */
public record SparkResponse(String ideaId, long amount, long balance) {}
