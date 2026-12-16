package com.affiliateLink.affiliate.internal.listeners;

import com.affiliateLink.affiliate.internal.services.ParticipationService;
import com.affiliateLink.offer.CampaignMiseEnPause;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class CampaignPausedListener {

    private final ParticipationService participationService;

    CampaignPausedListener(ParticipationService participationService) {
        this.participationService = participationService;
    }

    @ApplicationModuleListener
    void on(CampaignMiseEnPause event) {
        participationService.deactivateAllFor(event.campaignId());
    }
}