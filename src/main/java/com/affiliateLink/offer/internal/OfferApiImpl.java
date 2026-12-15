package com.affiliateLink.offer.internal;

import com.affiliateLink.offer.CampaignInfo;
import com.affiliateLink.offer.OfferApi;
import com.affiliateLink.offer.internal.entities.Campaign;
import com.affiliateLink.offer.internal.repositories.CampaignRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


@Service
@Transactional(readOnly = true)
public class OfferApiImpl implements OfferApi {

    private final CampaignRepository cr;

    public OfferApiImpl(CampaignRepository cr) {
        this.cr = cr;
    }

    @Override
    public boolean isCampaignActive(Long CampaignId) {
        return cr.findById(CampaignId)
                .map(campaign -> campaign.getStatus() == Campaign.Status.ACTIVE)
                .orElse(false);
    }

    @Override
    public Optional<String> getLandingUrl(Long campaignId) {
        return cr.findById(campaignId).map(c -> c.getOffer().getLandingUrl());
    }

    @Override
    public Optional<CampaignInfo> getCampaign(Long campaignId) {
        return cr.findById(campaignId)
                .map(c -> new CampaignInfo(c.getId(), c.getOffer().getAdvertiserId(),
                        c.getStatus().name(), c.getPayoutModel().name(), c.getPayoutValue(),
                        c.getBudget(), c.getOffer().getLandingUrl()));
    }

    @Override
    public List<Long> getCampaignIdsOf(Long advertiserId) {
        return cr.findByOfferAdvertiserId(advertiserId).stream().map(Campaign::getId).toList();
    }
}
