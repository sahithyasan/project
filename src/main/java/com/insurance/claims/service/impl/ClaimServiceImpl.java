package com.insurance.claims.service.impl;

import com.insurance.claims.dto.AdditionalInformationRequest;
import com.insurance.claims.dto.AssessmentRequest;
import com.insurance.claims.dto.AssignmentRequest;
import com.insurance.claims.dto.ClaimResponse;
import com.insurance.claims.dto.CreateClaimRequest;
import com.insurance.claims.dto.DecisionRequest;
import com.insurance.claims.dto.InformationRequest;
import com.insurance.claims.dto.ManagerSummaryResponse;
import com.insurance.claims.entity.Claim;
import com.insurance.claims.entity.ClaimStatus;
import com.insurance.claims.exception.ClaimNotFoundException;
import com.insurance.claims.exception.InvalidClaimStateException;
import com.insurance.claims.repository.ClaimRepository;
import com.insurance.claims.service.ClaimService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class ClaimServiceImpl implements ClaimService {

    private static final List<ClaimStatus> PENDING_STATUSES = List.of(
            ClaimStatus.NEW,
            ClaimStatus.ASSIGNED,
            ClaimStatus.UNDER_REVIEW,
            ClaimStatus.ADDITIONAL_INFO_REQUIRED
    );
    private static final List<ClaimStatus> PENDING_EXPOSURE_STATUSES = List.of(
            ClaimStatus.NEW,
            ClaimStatus.ASSIGNED,
            ClaimStatus.UNDER_REVIEW,
            ClaimStatus.ADDITIONAL_INFO_REQUIRED
    );

    private final ClaimRepository claimRepository;

    public ClaimServiceImpl(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    @Override
    public ClaimResponse createClaim(CreateClaimRequest request) {
        Claim claim = new Claim();
        claim.setCustomerName(request.customerName().trim());
        claim.setCustomerEmail(request.customerEmail().trim().toLowerCase());
        claim.setCustomerPhone(trimToNull(request.customerPhone()));
        claim.setPolicyNumber(request.policyNumber().trim());
        claim.setIncidentDate(request.incidentDate());
        claim.setIncidentDescription(request.incidentDescription().trim());
        claim.setIncidentLocation(request.incidentLocation().trim());
        claim.setEstimatedLoss(request.estimatedLoss());
        Claim saved = claimRepository.save(claim);
        return ClaimResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ClaimResponse getClaim(UUID id) {
        return ClaimResponse.from(findClaim(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getCustomerClaims(String customerEmail) {
        return claimRepository.findByCustomerEmailIgnoreCaseOrderBySubmittedAtDesc(customerEmail.trim())
                .stream().map(ClaimResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getStaffClaims(ClaimStatus status) {
        List<Claim> claims = status == null
                ? claimRepository.findAllByOrderBySubmittedAtAsc()
                : claimRepository.findByStatusOrderBySubmittedAtAsc(status);
        return claims.stream().map(ClaimResponse::from).toList();
    }

    @Override
    public ClaimResponse addAdditionalInformation(UUID id, AdditionalInformationRequest request) {
        Claim claim = findClaim(id);
        if (claim.getStatus() != ClaimStatus.ADDITIONAL_INFO_REQUIRED) {
            throw new InvalidClaimStateException("Additional information was not requested for this claim");
        }
        claim.setAdditionalInformation(request.information().trim());
        claim.setStatus(claim.getAssignedTo() == null ? ClaimStatus.NEW : ClaimStatus.ASSIGNED);
        return ClaimResponse.from(claimRepository.save(claim));
    }

    @Override
    public ClaimResponse assignClaim(UUID id, AssignmentRequest request) {
        Claim claim = findClaim(id);
        requireStatus(claim, ClaimStatus.NEW, ClaimStatus.ASSIGNED, ClaimStatus.ADDITIONAL_INFO_REQUIRED);
        claim.setAssignedTo(request.staffName().trim());
        claim.setStatus(ClaimStatus.ASSIGNED);
        return ClaimResponse.from(claimRepository.save(claim));
    }

    @Override
    public ClaimResponse assessClaim(UUID id, AssessmentRequest request) {
        Claim claim = findClaim(id);
        requireStatus(claim, ClaimStatus.ASSIGNED, ClaimStatus.UNDER_REVIEW);
        claim.setEstimatedLoss(request.estimatedLoss());
        claim.setAssessmentNotes(trimToNull(request.notes()));
        claim.setStatus(ClaimStatus.UNDER_REVIEW);
        return ClaimResponse.from(claimRepository.save(claim));
    }

    @Override
    public ClaimResponse requestInformation(UUID id, InformationRequest request) {
        Claim claim = findClaim(id);
        requireStatus(claim, ClaimStatus.ASSIGNED, ClaimStatus.UNDER_REVIEW);
        claim.setAssessmentNotes(request.message().trim());
        claim.setStatus(ClaimStatus.ADDITIONAL_INFO_REQUIRED);
        Claim saved = claimRepository.save(claim);
        return ClaimResponse.from(saved);
    }

    @Override
    public ClaimResponse decideClaim(UUID id, DecisionRequest request) {
        Claim claim = findClaim(id);
        requireStatus(claim, ClaimStatus.UNDER_REVIEW);
        claim.setAssessmentNotes(trimToNull(request.notes()));
        if (request.decision() == DecisionRequest.Decision.APPROVE) {
            if (request.approvedAmount() == null) {
                throw new InvalidClaimStateException("approvedAmount is required for an approval");
            }
            if (request.approvedAmount().compareTo(claim.getEstimatedLoss()) > 0) {
                throw new InvalidClaimStateException("approvedAmount cannot exceed the assessed estimatedLoss");
            }
            claim.setApprovedAmount(request.approvedAmount());
            claim.setStatus(ClaimStatus.APPROVED);
        } else {
            if (request.approvedAmount() != null) {
                throw new InvalidClaimStateException("approvedAmount must not be provided for a rejection");
            }
            claim.setApprovedAmount(null);
            claim.setStatus(ClaimStatus.REJECTED);
        }
        return ClaimResponse.from(claimRepository.save(claim));
    }

    @Override
    public ClaimResponse settleClaim(UUID id) {
        Claim claim = findClaim(id);
        requireStatus(claim, ClaimStatus.APPROVED);
        claim.setStatus(ClaimStatus.SETTLED);
        return ClaimResponse.from(claimRepository.save(claim));
    }

    @Override
    @Transactional(readOnly = true)
    public ManagerSummaryResponse getManagerSummary() {
        Map<ClaimStatus, Long> counts = new EnumMap<>(ClaimStatus.class);
        for (ClaimStatus status : ClaimStatus.values()) {
            counts.put(status, claimRepository.countByStatusIn(List.of(status)));
        }
        Map<String, Long> countsByStatus = new java.util.LinkedHashMap<>();
        counts.forEach((status, count) -> countsByStatus.put(status.name(), count));
        BigDecimal exposure = claimRepository.sumEstimatedLossByStatusIn(PENDING_EXPOSURE_STATUSES)
                .add(claimRepository.sumApprovedAmountByStatusIn(List.of(ClaimStatus.APPROVED)));
        return new ManagerSummaryResponse(
                claimRepository.countByStatusIn(PENDING_STATUSES),
                exposure,
                countsByStatus
        );
    }

    private Claim findClaim(UUID id) {
        return claimRepository.findById(id).orElseThrow(() -> new ClaimNotFoundException(id));
    }

    private void requireStatus(Claim claim, ClaimStatus... allowed) {
        for (ClaimStatus status : allowed) {
            if (claim.getStatus() == status) {
                return;
            }
        }
        throw new InvalidClaimStateException(
                "Claim in status " + claim.getStatus() + " cannot perform this operation"
        );
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
