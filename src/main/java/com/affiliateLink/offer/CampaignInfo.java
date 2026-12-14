package com.affiliateLink.offer;

import java.math.BigDecimal;

public record CampaignInfo(Long id, Long advertiserId, String status,
                           String payoutModel, BigDecimal payoutValue,
                           BigDecimal budget, String landingUrl) {}