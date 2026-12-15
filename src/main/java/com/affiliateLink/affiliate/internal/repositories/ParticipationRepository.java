package com.affiliateLink.affiliate.internal.repositories;

import com.affiliateLink.affiliate.internal.entities.Participation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {
    boolean existsByPublisherIdAndCampaignId(Long publisherId, Long campaignId);
    Optional<Participation> findByCode(String code);
    Page<Participation> findByPublisherId(Long publisherId, Pageable pageable);
}