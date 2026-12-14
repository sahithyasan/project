package com.insurance.claims.controller;

import com.insurance.claims.dto.AssessmentRequest;
import com.insurance.claims.dto.AssignmentRequest;
import com.insurance.claims.dto.ClaimResponse;
import com.insurance.claims.dto.DecisionRequest;
import com.insurance.claims.dto.InformationRequest;
import com.insurance.claims.entity.ClaimStatus;
import com.insurance.claims.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/staff/claims")
public class StaffClaimController {

    private final ClaimService claimService;

    public StaffClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @GetMapping
    public List<ClaimResponse> getClaims(@RequestParam(required = false) ClaimStatus status) {
        return claimService.getStaffClaims(status);
    }

    @PatchMapping("/{id}/assignment")
    public ClaimResponse assignClaim(
            @PathVariable UUID id,
            @Valid @RequestBody AssignmentRequest request
    ) {
        return claimService.assignClaim(id, request);
    }

    @PatchMapping("/{id}/assessment")
    public ClaimResponse assessClaim(
            @PathVariable UUID id,
            @Valid @RequestBody AssessmentRequest request
    ) {
        return claimService.assessClaim(id, request);
    }

    @PostMapping("/{id}/request-information")
    public ClaimResponse requestInformation(
            @PathVariable UUID id,
            @Valid @RequestBody InformationRequest request
    ) {
        return claimService.requestInformation(id, request);
    }

    @PostMapping("/{id}/decision")
    public ClaimResponse decideClaim(
            @PathVariable UUID id,
            @Valid @RequestBody DecisionRequest request
    ) {
        return claimService.decideClaim(id, request);
    }

    @PostMapping("/{id}/settlement")
    public ClaimResponse settleClaim(@PathVariable UUID id) {
        return claimService.settleClaim(id);
    }
}
