package com.affiliateLink.affiliate.internal.services;

import com.affiliateLink.affiliate.internal.entities.CampaignBudget;
import com.affiliateLink.affiliate.internal.repositories.CampaignBudgetRepository;
import com.affiliateLink.common.event.BudgetEpuise;
import com.affiliateLink.offer.CampaignInfo;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class BudgetService {

    private final CampaignBudgetRepository budgetRepository;
    private final ApplicationEventPublisher events;

    public BudgetService(CampaignBudgetRepository budgetRepository, ApplicationEventPublisher events) {
        this.budgetRepository = budgetRepository;
        this.events = events;
    }

    // Must run inside a transaction. Returns false if the budget is not enough.
    public boolean reserve(CampaignInfo campaign, BigDecimal amount) {
        CampaignBudget budget = lock(campaign);

        if (budget.remaining().compareTo(amount) < 0) {
            return false;
        }
        budget.spend(amount);

        // Not enough left for one more commission? Tell the others.
        BigDecimal smallestNext = campaign.payoutModel().equals("CPA_PERCENT")
                ? new BigDecimal("0.01")
                : campaign.payoutValue();
        if (budget.remaining().compareTo(smallestNext) < 0) {
            events.publishEvent(new BudgetEpuise(campaign.id()));
        }
        return true;
    }

    // Locks the wallet row. The first time, the wallet is created from the campaign's budget.
    private CampaignBudget lock(CampaignInfo campaign) {
        return budgetRepository.findForUpdate(campaign.id()).orElseGet(() -> {
            budgetRepository.insertIfMissing(campaign.id(), campaign.budget());
            return budgetRepository.findForUpdate(campaign.id()).orElseThrow();
        });
    }

    public void release(Long campaignId, BigDecimal amount) {
        CampaignBudget budget = budgetRepository.findForUpdate(campaignId).orElseThrow();
        budget.release(amount);
    }
}