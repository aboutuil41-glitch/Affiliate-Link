package com.affiliateLink.affiliate.internal.repositories;

import com.affiliateLink.affiliate.internal.entities.Participation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {
    boolean existsByPublisherIdAndCampaignId(Long publisherId, Long campaignId);
}