package com.affiliateLink.offer.internal.services;

import com.affiliateLink.common.exception.BadRequestException;
import com.affiliateLink.common.exception.BusinessRuleException;
import com.affiliateLink.common.exception.ForbiddenException;
import com.affiliateLink.common.exception.ResourceNotFoundException;
import com.affiliateLink.offer.CampaignMiseEnPause;
import com.affiliateLink.offer.internal.dto.CampaignRequest;
import com.affiliateLink.offer.internal.dto.CampaignResponse;
import com.affiliateLink.offer.internal.entities.Campaign;
import com.affiliateLink.offer.internal.entities.Offer;
import com.affiliateLink.offer.internal.mappers.CampaignMapper;
import com.affiliateLink.offer.internal.repositories.CampaignRepository;
import com.affiliateLink.offer.internal.repositories.OfferRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CampaignService {

    private static final Logger log = LoggerFactory.getLogger(CampaignService.class);
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final CampaignRepository campaignRepository;
    private final OfferRepository offerRepository;
    private final AdvertiserChecker advertiserChecker;
    private final CampaignMapper campaignMapper;
    private final ApplicationEventPublisher events;
    private final MeterRegistry meters;

    public CampaignService(CampaignRepository campaignRepository, OfferRepository offerRepository,
                           AdvertiserChecker advertiserChecker, CampaignMapper campaignMapper,
                           ApplicationEventPublisher events, MeterRegistry meters) {
        this.campaignRepository = campaignRepository;
        this.offerRepository = offerRepository;
        this.advertiserChecker = advertiserChecker;
        this.campaignMapper = campaignMapper;
        this.events = events;
        this.meters = meters;
    }

    @Transactional
    public CampaignResponse create(Long offerId, CampaignRequest request, String subject) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found: " + offerId));

        Long advertiserId = advertiserChecker.requireActiveBySubject(subject);
        if (!offer.getAdvertiserId().equals(advertiserId)) {
            log.warn("Advertiser {} tried to add a campaign to offer {}", advertiserId, offerId);
            throw new ForbiddenException("You do not own this offer");
        }

        validate(request);

        Campaign campaign = campaignMapper.toEntity(request);
        campaign.setOffer(offer);
        Campaign saved = campaignRepository.save(campaign);
        log.info("Campaign {} created for offer {}", saved.getId(), offerId);
        return campaignMapper.toResponse(saved);
    }

    @Transactional
    public void changeStatus(Long campaignId, Campaign.Status target, String subject) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found: " + campaignId));

        Long advertiserId = advertiserChecker.requireActiveBySubject(subject);
        if (!campaign.getOffer().getAdvertiserId().equals(advertiserId)) {
            log.warn("Advertiser {} tried to change campaign {} of another advertiser",
                    advertiserId, campaignId);
            throw new ForbiddenException("You do not own this campaign");
        }

        try {
            campaign.changeStatus(target);
        } catch (BusinessRuleException e) {
            log.warn("Status change refused for campaign {}: {}", campaignId, e.getMessage());
            throw e;
        }

        // The campaign stopped: its participations must stop too
        if (target == Campaign.Status.PAUSED || target == Campaign.Status.ENDED) {
            events.publishEvent(new CampaignMiseEnPause(campaignId));
        }

        // One active campaign per offer: pause the previous one
        if (target == Campaign.Status.ACTIVE) {
            campaignRepository
                    .findByOfferIdAndStatus(campaign.getOffer().getId(), Campaign.Status.ACTIVE)
                    .stream()
                    .filter(other -> !other.getId().equals(campaign.getId()))
                    .forEach(other -> {
                        pause(other);
                        log.info("Campaign {} paused because campaign {} was activated",
                                other.getId(), campaignId);
                    });
        }
        log.info("Campaign {} is now {}", campaignId, target);
    }

    // Called by the ProfileSuspended listener
    @Transactional
    public void pauseActiveCampaignsOf(Long advertiserId) {
        List<Campaign> active = campaignRepository
                .findByOfferAdvertiserIdAndStatus(advertiserId, Campaign.Status.ACTIVE);

        active.forEach(this::pause);
        meters.counter("affiliate.campagnes.pauses", "cause", "advertiser_suspendu").increment(active.size());

        log.info("{} campaign(s) paused for suspended advertiser {}", active.size(), advertiserId);
    }

    // Called by the BudgetEpuise listener. Safe to call twice: it does nothing if not active.
    @Transactional
    public void pauseBecauseBudgetIsEmpty(Long campaignId) {
        campaignRepository.findById(campaignId)
                .filter(c -> c.getStatus() == Campaign.Status.ACTIVE)
                .ifPresent(c -> {
                    pause(c);
                    meters.counter("affiliate.campagnes.pauses", "cause", "budget_epuise").increment();
                    log.info("Campaign {} paused: budget exhausted", campaignId);
                });
    }

    public List<CampaignResponse> list(Campaign.Status status) {
        List<Campaign> campaigns = (status == null)
                ? campaignRepository.findAll()
                : campaignRepository.findByStatus(status);
        return campaigns.stream().map(campaignMapper::toResponse).toList();
    }

    // Pause one campaign and tell the other modules
    private void pause(Campaign campaign) {
        campaign.changeStatus(Campaign.Status.PAUSED);
        events.publishEvent(new CampaignMiseEnPause(campaign.getId()));
    }

    private void validate(CampaignRequest r) {
        if (!r.endDate().isAfter(r.startDate())) {
            throw new BadRequestException("End date must be after start date");
        }
        BigDecimal value = r.payoutValue();
        if (r.payoutModel() == Campaign.PayoutModel.CPA_PERCENT) {
            if (value.signum() <= 0 || value.compareTo(HUNDRED) > 0) {
                throw new BadRequestException("Percentage must be between 0 and 100");
            }
        } else if (value.signum() <= 0) {
            throw new BadRequestException("Payout value must be greater than 0");
        }
    }
}