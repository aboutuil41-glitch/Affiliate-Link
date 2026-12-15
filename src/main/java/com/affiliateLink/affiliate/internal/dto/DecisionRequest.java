package com.affiliateLink.affiliate.internal.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisionRequest(@NotNull Decision decision, @Size(max = 255) String reason) {
    public enum Decision { VALIDER, REFUSER }
}