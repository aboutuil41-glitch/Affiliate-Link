package com.affiliateLink.affiliate.internal.services;

import com.affiliateLink.affiliate.internal.entities.Click;
import com.affiliateLink.affiliate.internal.entities.Participation;
import com.affiliateLink.affiliate.internal.repositories.ClickRepository;
import com.affiliateLink.affiliate.internal.repositories.ParticipationRepository;
import com.affiliateLink.common.exception.ResourceNotFoundException;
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
    private final String salt;

    public TrackingService(ParticipationRepository participationRepository,
                           ClickRepository clickRepository, Checker checker,
                           @Value("${app.tracking.salt}") String salt) {
        this.participationRepository = participationRepository;
        this.clickRepository = clickRepository;
        this.checker = checker;
        this.salt = salt;
    }

    @Transactional
    public String trackClick(String code, String ip) {
        Participation participation = participationRepository.findByCode(code)
                .filter(Participation::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Link not found"));

        String landingUrl = checker.requireLandingUrl(participation.getCampaignId());

        String ipHash = hash(salt + ":" + ip);
        String clickId = UUID.randomUUID().toString();

        boolean recent = clickRepository
                .existsByParticipationIdAndIpHashAndBillableTrueAndClickedAtAfter(
                        participation.getId(), ipHash, LocalDateTime.now().minusMinutes(10));

        clickRepository.save(new Click(participation.getId(), clickId, ipHash, !recent));

        return UriComponentsBuilder.fromUriString(landingUrl)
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