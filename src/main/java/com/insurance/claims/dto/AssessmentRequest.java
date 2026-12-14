package com.insurance.claims.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AssessmentRequest(
        @NotNull @PositiveOrZero BigDecimal estimatedLoss,
        @Size(max = 2000) String notes
) {
}
