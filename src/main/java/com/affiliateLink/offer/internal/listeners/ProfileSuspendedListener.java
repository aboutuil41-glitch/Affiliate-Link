package com.affiliateLink.offer.internal.listeners;

import com.affiliateLink.offer.internal.services.CampaignService;
import com.affiliateLink.profile.ProfileSuspended;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class ProfileSuspendedListener {

    private final CampaignService campaignService;

    ProfileSuspendedListener(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @ApplicationModuleListener
    void on(ProfileSuspended event) {
        campaignService.pauseActiveCampaignsOf(event.profileId());
    }
}