package com.insurance.claims.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ManagerSummaryResponse(
        long pendingClaims,
        BigDecimal liabilityExposure,
        Map<String, Long> claimsByStatus
) {
}
