package com.insurance.claims.dto;

import com.insurance.claims.entity.Claim;
import com.insurance.claims.entity.ClaimStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimResponse(
        UUID id,
        String customerName,
        String customerEmail,
        String customerPhone,
        String policyNumber,
        LocalDate incidentDate,
        String incidentDescription,
        String incidentLocation,
        BigDecimal estimatedLoss,
        BigDecimal approvedAmount,
        ClaimStatus status,
        String assignedTo,
        String additionalInformation,
        String assessmentNotes,
        LocalDateTime submittedAt,
        LocalDateTime updatedAt
) {
    public static ClaimResponse from(Claim claim) {
        return new ClaimResponse(
                claim.getId(),
                claim.getCustomerName(),
                claim.getCustomerEmail(),
                claim.getCustomerPhone(),
                claim.getPolicyNumber(),
                claim.getIncidentDate(),
                claim.getIncidentDescription(),
                claim.getIncidentLocation(),
                claim.getEstimatedLoss(),
                claim.getApprovedAmount(),
                claim.getStatus(),
                claim.getAssignedTo(),
                claim.getAdditionalInformation(),
                claim.getAssessmentNotes(),
                claim.getSubmittedAt(),
                claim.getUpdatedAt()
        );
    }
}
