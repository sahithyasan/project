package com.insurance.claims.service;

import com.insurance.claims.dto.AdditionalInformationRequest;
import com.insurance.claims.dto.AssessmentRequest;
import com.insurance.claims.dto.AssignmentRequest;
import com.insurance.claims.dto.ClaimResponse;
import com.insurance.claims.dto.CreateClaimRequest;
import com.insurance.claims.dto.DecisionRequest;
import com.insurance.claims.dto.InformationRequest;
import com.insurance.claims.dto.ManagerSummaryResponse;
import com.insurance.claims.entity.ClaimStatus;

import java.util.List;
import java.util.UUID;

public interface ClaimService {
    ClaimResponse createClaim(CreateClaimRequest request);
    ClaimResponse getClaim(UUID id);
    List<ClaimResponse> getCustomerClaims(String customerEmail);
    List<ClaimResponse> getStaffClaims(ClaimStatus status);
    ClaimResponse addAdditionalInformation(UUID id, AdditionalInformationRequest request);
    ClaimResponse assignClaim(UUID id, AssignmentRequest request);
    ClaimResponse assessClaim(UUID id, AssessmentRequest request);
    ClaimResponse requestInformation(UUID id, InformationRequest request);
    ClaimResponse decideClaim(UUID id, DecisionRequest request);
    ClaimResponse settleClaim(UUID id);
    ManagerSummaryResponse getManagerSummary();
}
