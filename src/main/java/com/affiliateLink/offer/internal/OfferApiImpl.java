package com.affiliateLink.offer.internal;

import com.affiliateLink.offer.OfferApi;
import com.affiliateLink.offer.internal.entities.Campaign;
import com.affiliateLink.offer.internal.repositories.CampaignRepository;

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

}
