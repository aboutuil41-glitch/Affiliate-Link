package com.affiliateLink.affiliate.internal.dto;

import com.affiliateLink.affiliate.internal.entities.Commission;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CommissionResponse(Long id, Long campaignId, BigDecimal amount,
                                 Commission.Status status, String reason, LocalDateTime createdAt) {}
