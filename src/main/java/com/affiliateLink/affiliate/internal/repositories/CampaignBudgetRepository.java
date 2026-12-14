package com.affiliateLink.affiliate.internal.repositories;

import com.affiliateLink.affiliate.internal.entities.CampaignBudget;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface CampaignBudgetRepository extends JpaRepository<CampaignBudget, Long> {

    // SELECT ... FOR UPDATE: whoever comes second waits here
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from CampaignBudget b where b.campaignId = :id")
    Optional<CampaignBudget> findForUpdate(@Param("id") Long id);

    @Modifying
    @Query(value = "INSERT IGNORE INTO campaign_budgets (campaign_id, total, spent) VALUES (:id, :total, 0)",
            nativeQuery = true)
    void insertIfMissing(@Param("id") Long id, @Param("total") BigDecimal total);
}