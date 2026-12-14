package com.insurance.claims.repository;

import com.insurance.claims.entity.Claim;
import com.insurance.claims.entity.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ClaimRepository extends JpaRepository<Claim, UUID> {

    List<Claim> findByCustomerEmailIgnoreCaseOrderBySubmittedAtDesc(String customerEmail);

    List<Claim> findAllByOrderBySubmittedAtAsc();

    List<Claim> findByStatusOrderBySubmittedAtAsc(ClaimStatus status);

    long countByStatusIn(Collection<ClaimStatus> statuses);

    @Query("select coalesce(sum(c.estimatedLoss), 0) from Claim c where c.status in :statuses")
    BigDecimal sumEstimatedLossByStatusIn(@Param("statuses") Collection<ClaimStatus> statuses);

    @Query("select coalesce(sum(c.approvedAmount), 0) from Claim c where c.status in :statuses")
    BigDecimal sumApprovedAmountByStatusIn(@Param("statuses") Collection<ClaimStatus> statuses);
}
