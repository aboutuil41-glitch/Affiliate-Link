package com.affiliateLink.affiliate.internal.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "campaign_budgets")
@Getter
@NoArgsConstructor
public class CampaignBudget {

    @Id
    @Column(name = "campaign_id")
    private Long campaignId;

    @Column(nullable = false)
    private BigDecimal total;

    @Column(nullable = false)
    private BigDecimal spent;

    public BigDecimal remaining() {
        return total.subtract(spent);
    }

    public void spend(BigDecimal amount) {
        this.spent = spent.add(amount);
    }

    public void release(BigDecimal amount) {
        this.spent = spent.subtract(amount);
    }
}