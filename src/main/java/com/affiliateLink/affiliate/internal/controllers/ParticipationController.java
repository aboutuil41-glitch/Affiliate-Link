package com.affiliateLink.affiliate.internal.controllers;

import com.affiliateLink.affiliate.internal.dto.ParticipationResponse;
import com.affiliateLink.affiliate.internal.services.ParticipationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/campaigns")
public class ParticipationController {

    private final ParticipationService participationService;

    public ParticipationController(ParticipationService participationService) {
        this.participationService = participationService;
    }

    @PostMapping("/{campaignId}/participations")
    public ResponseEntity<ParticipationResponse> join(@PathVariable Long campaignId,
                                                      Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(participationService.join(campaignId, authentication.getName()));
    }
}