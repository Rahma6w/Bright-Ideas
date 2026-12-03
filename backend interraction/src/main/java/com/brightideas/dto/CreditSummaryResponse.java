package com.brightideas.dto;

import java.util.List;

public record CreditSummaryResponse(long balance, List<TransactionResponse> recentTransactions) {}
