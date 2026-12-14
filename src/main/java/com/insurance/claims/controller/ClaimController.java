package com.insurance.claims.controller;

import com.insurance.claims.dto.AdditionalInformationRequest;
import com.insurance.claims.dto.ClaimResponse;
import com.insurance.claims.dto.CreateClaimRequest;
import com.insurance.claims.service.ClaimService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse createClaim(@Valid @RequestBody CreateClaimRequest request) {
        return claimService.createClaim(request);
    }

    @GetMapping("/{id}")
    public ClaimResponse getClaim(@PathVariable UUID id) {
        return claimService.getClaim(id);
    }

    @GetMapping
    public List<ClaimResponse> getCustomerClaims(
            @RequestParam @NotBlank @Email String customerEmail
    ) {
        return claimService.getCustomerClaims(customerEmail);
    }

    @PostMapping("/{id}/additional-information")
    public ClaimResponse addAdditionalInformation(
            @PathVariable UUID id,
            @Valid @RequestBody AdditionalInformationRequest request
    ) {
        return claimService.addAdditionalInformation(id, request);
    }
}
