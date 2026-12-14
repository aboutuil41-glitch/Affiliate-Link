package com.affiliateLink.affiliate.internal.dto;

import com.affiliateLink.affiliate.internal.entities.Conversion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PostbackRequest(
        @NotBlank String clickId,
        @NotBlank @Size(max = 100) String orderId,
        @NotNull Conversion.Type type,
        @Positive BigDecimal orderAmount
) {}