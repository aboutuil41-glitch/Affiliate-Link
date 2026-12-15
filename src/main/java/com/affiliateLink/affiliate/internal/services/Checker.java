package com.affiliateLink.affiliate.internal.services;

import com.affiliateLink.common.exception.BusinessRuleException;
import com.affiliateLink.common.exception.ForbiddenException;
import com.affiliateLink.common.exception.ResourceNotFoundException;
import com.affiliateLink.offer.CampaignInfo;
import com.affiliateLink.offer.OfferApi;
import com.affiliateLink.profile.ProfileApi;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class Checker {

    private final ProfileApi profileApi;
    private final OfferApi offerApi;

    Checker(ProfileApi profileApi, OfferApi offerApi) {
        this.profileApi = profileApi;
        this.offerApi = offerApi;
    }

    Long requirePublisher(String subject) {
        Long id;
        try {
            id = Long.valueOf(subject);
        } catch (NumberFormatException e) {
            throw new ForbiddenException("Only publishers can do this");
        }
        if (!profileApi.isPublisherActive(id)) {
            throw new BusinessRuleException("Publisher is not active");
        }
        return id;
    }

    void requireActiveCampaign(Long campaignId) {
        if (!offerApi.isCampaignActive(campaignId)) {
            throw new BusinessRuleException("Campaign is not active");
        }
    }

    String requireLandingUrl(Long campaignId) {
        if (!offerApi.isCampaignActive(campaignId)) {
            throw new ResourceNotFoundException("Link not found");
        }
        return offerApi.getLandingUrl(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Link not found"));
    }

    Long requireAdvertiser(String subject) {
        Long id;
        try {
            id = Long.valueOf(subject);
        } catch (NumberFormatException e) {
            throw new ForbiddenException("Only advertisers can do this");
        }
        if (!profileApi.isActive(id)) {
            throw new BusinessRuleException("Advertiser is not active");
        }
        return id;
    }

    CampaignInfo requireCampaign(Long campaignId) {
        return offerApi.getCampaign(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));
    }

    CampaignInfo requireTrackableCampaign(Long campaignId) {
        CampaignInfo campaign = offerApi.getCampaign(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Link not found"));
        if (!"ACTIVE".equals(campaign.status())) {
            throw new ResourceNotFoundException("Link not found");
        }
        return campaign;
    }

    Long idOf(String subject) {
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException e) {
            throw new ForbiddenException("Invalid account");
        }
    }

    List<Long> campaignIdsOf(Long advertiserId) {
        return offerApi.getCampaignIdsOf(advertiserId);
    }


}