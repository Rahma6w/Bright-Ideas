package com.brightideas.dto;

import jakarta.validation.constraints.NotBlank;

public record PurchaseRequest(@NotBlank String packId) {}
