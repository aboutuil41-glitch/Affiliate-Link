package com.affiliateLink.affiliate.internal.repositories;

import com.affiliateLink.affiliate.internal.entities.Click;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface ClickRepository extends JpaRepository<Click, Long> {
    boolean existsByParticipationIdAndIpHashAndBillableTrueAndClickedAtAfter(
            Long participationId, String ipHash, LocalDateTime after);
    Optional<Click> findByClickId(String clickId);
}