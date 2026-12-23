package com.affiliateLink.affiliate.internal.services;

import com.affiliateLink.affiliate.internal.config.AffiliateProperties;
import com.affiliateLink.affiliate.internal.entities.Click;
import com.affiliateLink.affiliate.internal.entities.Participation;
import com.affiliateLink.affiliate.internal.repositories.ClickRepository;
import com.affiliateLink.affiliate.internal.repositories.ParticipationRepository;
import com.affiliateLink.common.exception.ResourceNotFoundException;
import com.affiliateLink.offer.CampaignInfo;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class TrackingService {

    private final ParticipationRepository participationRepository;
    private final ClickRepository clickRepository;
    private final Checker checker;
    private final CommissionService commissionService;
    private final String salt;
    private final AffiliateProperties properties;
    private final MeterRegistry meters;
    private static final Logger log = LoggerFactory.getLogger(TrackingService.class);


    public TrackingService(ParticipationRepository participationRepository,
                           ClickRepository clickRepository, Checker checker,
                           CommissionService commissionService, AffiliateProperties properties, MeterRegistry meters,
                           @Value("${app.tracking.salt}") String salt) {
        this.participationRepository = participationRepository;
        this.clickRepository = clickRepository;
        this.checker = checker;
        this.commissionService = commissionService;
        this.salt = salt;
        this.properties = properties;
        this.meters = meters;
    }

    // Returns the url to redirect to
    @Transactional
    public String trackClick(String code, String ip) {
        Participation participation = participationRepository.findByCode(code)
                .filter(Participation::isActive)
                .orElseThrow(() -> {
                    log.debug("Click refused: unknown or inactive link code");
                    return new ResourceNotFoundException("Link not found");
                });

        CampaignInfo campaign = checker.requireTrackableCampaign(participation.getCampaignId());

        String ipHash = hash(salt + ":" + ip);
        String clickId = UUID.randomUUID().toString();

        boolean recent = clickRepository
                .existsByParticipationIdAndIpHashAndBillableTrueAndClickedAtAfter(
                        participation.getId(), ipHash,
                        LocalDateTime.now().minusMinutes(properties.billableClickGapMinutes()));
        boolean billable = !recent;

        Click click = clickRepository.save(new Click(participation.getId(), clickId, ipHash, billable));
        meters.counter("affiliate.clics", "facturable", String.valueOf(billable)).increment();
        log.debug("Click {} recorded (billable={}, participation {})", clickId, billable, participation.getId());

        // CPC: only a billable click earns a commission
        if (billable && campaign.payoutModel().equals("CPC")) {
            commissionService.createForClick(click, participation, campaign);
        }

        return UriComponentsBuilder.fromUriString(campaign.landingUrl())
                .queryParam("aff_click_id", clickId)
                .build().toUriString();


    }

    private String hash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}