package com.insurance.claims.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record DecisionRequest(
        @NotNull Decision decision,
        @Positive BigDecimal approvedAmount,
        @Size(max = 2000) String notes
) {
    public enum Decision {
        APPROVE,
        REJECT
    }
}
