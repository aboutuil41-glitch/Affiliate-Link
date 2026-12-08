package com.affiliateLink.affiliate.internal.services;

import com.affiliateLink.affiliate.internal.dto.ConversionResponse;
import com.affiliateLink.affiliate.internal.dto.PostbackRequest;
import com.affiliateLink.affiliate.internal.entities.Click;
import com.affiliateLink.affiliate.internal.entities.Conversion;
import com.affiliateLink.affiliate.internal.entities.Participation;
import com.affiliateLink.affiliate.internal.mappers.ConversionMapper;
import com.affiliateLink.affiliate.internal.repositories.ClickRepository;
import com.affiliateLink.affiliate.internal.repositories.ConversionRepository;
import com.affiliateLink.affiliate.internal.repositories.ParticipationRepository;
import com.affiliateLink.common.exception.BusinessRuleException;
import com.affiliateLink.common.exception.ForbiddenException;
import com.affiliateLink.common.exception.ResourceNotFoundException;
import com.affiliateLink.offer.CampaignInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ConversionService {

    public record Result(ConversionResponse conversion, boolean created) {}

    private static final Logger log = LoggerFactory.getLogger(ConversionService.class);

    private final ConversionRepository conversionRepository;
    private final ClickRepository clickRepository;
    private final ParticipationRepository participationRepository;
    private final Checker checker;
    private final ConversionMapper conversionMapper;

    public ConversionService(ConversionRepository conversionRepository,
                             ClickRepository clickRepository,
                             ParticipationRepository participationRepository,
                             Checker checker, ConversionMapper conversionMapper) {
        this.conversionRepository = conversionRepository;
        this.clickRepository = clickRepository;
        this.participationRepository = participationRepository;
        this.checker = checker;
        this.conversionMapper = conversionMapper;
    }

    // No @Transactional here on purpose: if two identical requests arrive together,
    // the database refuses the second save and we can still answer 200.
    // Feature 4 will put the whole thing in one transaction.
    public Result declare(PostbackRequest request, String subject) {
        Long advertiserId = checker.requireAdvertiser(subject);

        // 1. idempotence first: already received? answer 200, create nothing
        Optional<Conversion> existing = conversionRepository
                .findByAdvertiserIdAndOrderId(advertiserId, request.orderId());
        if (existing.isPresent()) {
            return new Result(conversionMapper.toResponse(existing.get()), false);
        }

        // 2. the click must exist
        Click click = clickRepository.findByClickId(request.clickId())
                .orElseThrow(() -> new ResourceNotFoundException("Click not found"));
        Participation participation = participationRepository.findById(click.getParticipationId())
                .orElseThrow(() -> new ResourceNotFoundException("Click not found"));
        CampaignInfo campaign = checker.requireCampaign(participation.getCampaignId());

        // 3. the click must belong to one of the sender's campaigns
        if (!campaign.advertiserId().equals(advertiserId)) {
            log.warn("Advertiser {} tried to declare on a campaign of another advertiser", advertiserId);
            throw new ForbiddenException("You can only declare on your own campaigns");
        }

        // 4. the click must be less than 30 days old
        if (click.getClickedAt().isBefore(LocalDateTime.now().minusDays(30))) {
            throw new BusinessRuleException("Attribution window exceeded (30 days)");
        }

        // 5. the type must match the campaign model
        if (!typeMatches(campaign.payoutModel(), request.type())) {
            throw new BusinessRuleException("Type does not match the campaign payout model");
        }

        // 6. create the conversion
        Conversion conversion = new Conversion(advertiserId, campaign.id(), click.getId(),
                request.orderId(), request.type());
        try {
            conversion = conversionRepository.save(conversion);
        } catch (DataIntegrityViolationException e) {
            // same order sent at the same time: return the one that won
            Conversion winner = conversionRepository
                    .findByAdvertiserIdAndOrderId(advertiserId, request.orderId()).orElseThrow();
            return new Result(conversionMapper.toResponse(winner), false);
        }

        log.info("Conversion {} created for campaign {}", conversion.getId(), campaign.id());
        return new Result(conversionMapper.toResponse(conversion), true);
    }

    // CPL takes leads. CPA takes sales. CPC takes no postback.
    private boolean typeMatches(String payoutModel, Conversion.Type type) {
        return switch (payoutModel) {
            case "CPL" -> type == Conversion.Type.LEAD;
            case "CPA_FIXED", "CPA_PERCENT" -> type == Conversion.Type.SALE;
            default -> false;
        };
    }
}