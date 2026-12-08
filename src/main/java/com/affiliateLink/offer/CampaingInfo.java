package com.affiliateLink.offer;

import com.affiliateLink.offer.internal.entities.Campaign;

public record CampaingInfo(
        Long id,
        Campaign.Status status
) {
}
