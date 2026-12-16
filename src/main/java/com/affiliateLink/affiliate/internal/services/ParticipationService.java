package com.affiliateLink.affiliate.internal.services;

import com.affiliateLink.affiliate.internal.dto.ParticipationResponse;
import com.affiliateLink.affiliate.internal.entities.Participation;
import com.affiliateLink.affiliate.internal.mappers.ParticipationMapper;
import com.affiliateLink.affiliate.internal.repositories.ParticipationRepository;
import com.affiliateLink.common.exception.BusinessRuleException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ParticipationService {

    private static final Logger log = LoggerFactory.getLogger(ParticipationService.class);

    private final ParticipationRepository participationRepository;
    private final Checker checker;
    private final ParticipationMapper participationMapper;

    public ParticipationService(ParticipationRepository participationRepository, Checker checker,
                                ParticipationMapper participationMapper) {
        this.participationRepository = participationRepository;
        this.checker = checker;
        this.participationMapper = participationMapper;
    }

    @Transactional
    public ParticipationResponse join(Long campaignId, String subject) {
        Long publisherId = checker.requirePublisher(subject);

        checker.requireActiveCampaign(campaignId);

        if (participationRepository.existsByPublisherIdAndCampaignId(publisherId, campaignId)) {
            throw new BusinessRuleException("Already joined this campaign");
        }

        Participation participation = new Participation(publisherId, campaignId, generateCode());
        try {
            participation = participationRepository.saveAndFlush(participation);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessRuleException("Already joined this campaign");
        }

        log.info("Publisher {} joined campaign {}", publisherId, campaignId);
        return participationMapper.toResponse(participation);
    }

    private String generateCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    @Transactional
    public void deactivateAllFor(Long campaignId) {
        int count = participationRepository.deactivateByCampaignId(campaignId);
        log.info("{} participation(s) deactivated for campaign {}", count, campaignId);
    }
}