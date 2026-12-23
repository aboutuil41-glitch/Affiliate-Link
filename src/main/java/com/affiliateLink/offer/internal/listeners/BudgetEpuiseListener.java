package com.affiliateLink.offer.internal.listeners;

import com.affiliateLink.common.event.BudgetEpuise;
import com.affiliateLink.offer.internal.services.CampaignService;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class BudgetEpuiseListener {

    private final CampaignService campaignService;

    BudgetEpuiseListener(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @ApplicationModuleListener
    void on(BudgetEpuise event) {
        campaignService.pauseBecauseBudgetIsEmpty(event.campaignId());
    }
}
