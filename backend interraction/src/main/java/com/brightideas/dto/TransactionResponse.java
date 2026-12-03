package com.brightideas.dto;

import com.brightideas.entity.TransactionType;
import java.time.Instant;

public record TransactionResponse(String id, TransactionType type, long amount, String ideaId, Instant createdAt) {}
