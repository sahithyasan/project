package com.insurance.claims.repository;

import com.insurance.claims.entity.Claim;
import com.insurance.claims.entity.ClaimStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ClaimRepositoryTest {

    @Autowired
    private ClaimRepository claimRepository;

    @Test
    void persistsClaimAndSumsApprovedLiability() {
        Claim claim = new Claim();
        claim.setCustomerName("Alex Customer");
        claim.setCustomerEmail("alex@example.com");
        claim.setPolicyNumber("POL-1001");
        claim.setIncidentDate(LocalDate.of(2026, 1, 15));
        claim.setIncidentDescription("Water damage");
        claim.setIncidentLocation("Springfield");
        claim.setEstimatedLoss(new BigDecimal("2500.00"));
        claim.setApprovedAmount(new BigDecimal("2000.00"));
        claim.setStatus(ClaimStatus.APPROVED);

        Claim saved = claimRepository.saveAndFlush(claim);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getSubmittedAt()).isNotNull();
        assertThat(claimRepository.sumApprovedAmountByStatusIn(
                java.util.List.of(ClaimStatus.APPROVED)
        )).isEqualByComparingTo("2000.00");
        assertThat(claimRepository.sumEstimatedLossByStatusIn(
                java.util.List.of(ClaimStatus.APPROVED)
        )).isEqualByComparingTo("2500.00");
    }
}
