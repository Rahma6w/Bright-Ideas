package com.brightideas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record SparkRequest(@Min(1) @Max(1000) long amount) {}
