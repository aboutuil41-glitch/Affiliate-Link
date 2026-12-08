package com.affiliateLink.affiliate.internal.dto;


import com.affiliateLink.affiliate.internal.entities.Conversion;

import java.time.LocalDateTime;

public record ConversionResponse(Long id, Long campaignId, String orderId,
                                 Conversion.Type type, LocalDateTime createdAt) {}