package com.affiliateLink.affiliate.internal.config;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.affiliate")
public record AffiliateProperties(
        @Positive int attributionWindowDays,
        @Positive int billableClickGapMinutes,
        @Positive int postbacksPerMinute
) {}