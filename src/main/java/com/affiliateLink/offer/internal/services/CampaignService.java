package com.affiliateLink.offer.internal.services;

import com.affiliateLink.common.exception.BadRequestException;
import com.affiliateLink.common.exception.BusinessRuleException;
import com.affiliateLink.common.exception.ForbiddenException;
import com.affiliateLink.common.exception.ResourceNotFoundException;
import com.affiliateLink.offer.internal.dto.CampaignRequest;
import com.affiliateLink.offer.internal.dto.CampaignResponse;
import com.affiliateLink.offer.internal.entities.Campaign;
import com.affiliateLink.offer.internal.entities.Offer;
import com.affiliateLink.offer.internal.mappers.CampaignMapper;
import com.affiliateLink.offer.internal.repositories.CampaignRepository;
import com.affiliateLink.offer.internal.repositories.OfferRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;


@Service
@Transactional
public class CampaignService {

    private static final Logger log = LoggerFactory.getLogger(CampaignService.class);

    private final CampaignRepository campaignRepository;
    private final OfferRepository offerRepository;
    private final AdvertiserChecker advertiserChecker;
    private final CampaignMapper campaignMapper;

    public CampaignService(CampaignRepository campaignRepository, OfferRepository offerRepository,
                           AdvertiserChecker advertiserChecker, CampaignMapper campaignMapper) {
        this.campaignRepository = campaignRepository;
        this.offerRepository = offerRepository;
        this.advertiserChecker = advertiserChecker;
        this.campaignMapper = campaignMapper;
    }

    @Transactional
    public CampaignResponse create(Long offerId, CampaignRequest request, String email) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found: " + offerId));
        Long advertiserId = advertiserChecker.requireActiveByEmail(email);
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
    public void changeStatus(Long campaignId, Campaign.Status target, String email) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found: " + campaignId));

        Long advertiserId = advertiserChecker.requireActiveByEmail(email);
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

        if (target == Campaign.Status.ACTIVE) {
            campaignRepository
                    .findByOfferIdAndStatus(campaign.getOffer().getId(), Campaign.Status.ACTIVE)
                    .stream()
                    .filter(other -> !other.getId().equals(campaign.getId()))
                    .forEach(other -> {
                        other.changeStatus(Campaign.Status.PAUSED);
                        log.info("Campaign {} paused because campaign {} was activated",
                                other.getId(), campaignId);
                    });
        }
        log.info("Campaign {} is now {}", campaignId, target);
    }

    @Transactional(readOnly = true)
    public List<CampaignResponse> list(Campaign.Status status) {
        List<Campaign> campaigns = (status == null)
                ? campaignRepository.findAll()
                : campaignRepository.findByStatus(status);
        return campaigns.stream().map(campaignMapper::toResponse).toList();
    }

    private void validate(CampaignRequest r) {
        if (!r.endDate().isAfter(r.startDate())) {
            throw new BadRequestException("End date must be after start date");
        }
        if (r.budget().signum() <= 0) {
            throw new BadRequestException("Budget must be greater than 0");
        }
        if (r.payoutValue().signum() <= 0) {
            throw new BadRequestException("Payout value must be greater than 0");
        }
        if (r.payoutModel() == Campaign.PayoutModel.CPA_PERCENT
                && r.payoutValue().compareTo(new BigDecimal("100")) > 0) {
            throw new BadRequestException("Percentage must be between 0 and 100");
        }
    }

    @Transactional
    public void pauseActiveCampaignsOf(Long advertiserId) {
        List<Campaign> active = campaignRepository
                .findByOfferAdvertiserIdAndStatus(advertiserId, Campaign.Status.ACTIVE);

        active.forEach(c -> c.changeStatus(Campaign.Status.PAUSED));

        log.info("{} campaign(s) paused for suspended advertiser {}", active.size(), advertiserId);
    }
}