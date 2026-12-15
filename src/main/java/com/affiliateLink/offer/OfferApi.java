package com.affiliateLink.offer;

import java.util.List;
import java.util.Optional;

public interface OfferApi {
    boolean isCampaignActive(Long CampaignId);
    Optional<String> getLandingUrl(Long campaignId);
    Optional<CampaignInfo> getCampaign(Long campaignId);
    List<Long> getCampaignIdsOf(Long advertiserId);
}
