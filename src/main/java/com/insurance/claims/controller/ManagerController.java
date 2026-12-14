package com.insurance.claims.controller;

import com.insurance.claims.dto.ManagerSummaryResponse;
import com.insurance.claims.service.ClaimService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/manager")
public class ManagerController {

    private final ClaimService claimService;

    public ManagerController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @GetMapping("/summary")
    public ManagerSummaryResponse getSummary() {
        return claimService.getManagerSummary();
    }
}
