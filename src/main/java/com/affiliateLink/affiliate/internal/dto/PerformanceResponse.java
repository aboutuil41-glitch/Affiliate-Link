package com.affiliateLink.affiliate.internal.dto;

import com.affiliateLink.affiliate.internal.entities.Commission;

import java.math.BigDecimal;
import java.util.Map;

public record PerformanceResponse(
        Long campaignId,
        Long participationId,          // empty on the advertiser's view
        long clicks,
        long billableClicks,
        long nonBillableClicks,
        long conversions,
        Map<Commission.Status, BigDecimal> earningsByStatus,
        BigDecimal totalEarnings,      // EN_ATTENTE + VALIDEE. A refused commission is not counted.
        BigDecimal budget              // only on the advertiser's view
) {}