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
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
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
    private final BudgetService budgetService;
    private final CommissionService commissionService;
    private final TransactionTemplate transactionTemplate;

    public ConversionService(ConversionRepository conversionRepository, ClickRepository clickRepository,
                             ParticipationRepository participationRepository, Checker checker,
                             ConversionMapper conversionMapper, BudgetService budgetService,
                             CommissionService commissionService, TransactionTemplate transactionTemplate) {
        this.conversionRepository = conversionRepository;
        this.clickRepository = clickRepository;
        this.participationRepository = participationRepository;
        this.checker = checker;
        this.conversionMapper = conversionMapper;
        this.budgetService = budgetService;
        this.commissionService = commissionService;
        this.transactionTemplate = transactionTemplate;
    }

    public Result declare(PostbackRequest request, String subject) {
        Long advertiserId = checker.requireAdvertiser(subject);
        try {
            // everything inside is ONE transaction: if a step fails, nothing is saved
            return transactionTemplate.execute(status -> process(request, advertiserId));
        } catch (DataIntegrityViolationException e) {
            // the same order arrived twice at the same instant: the first one won
            Conversion winner = conversionRepository
                    .findByAdvertiserIdAndOrderId(advertiserId, request.orderId())
                    .orElseThrow(() -> e);
            return new Result(conversionMapper.toResponse(winner), false);
        }
    }

    private Result process(PostbackRequest request, Long advertiserId) {
        // 1. idempotence first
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

        // 3. only on the advertiser's own campaigns
        if (!campaign.advertiserId().equals(advertiserId)) {
            log.warn("Advertiser {} tried to declare on a campaign of another advertiser", advertiserId);
            throw new ForbiddenException("You can only declare on your own campaigns");
        }

        // 4. less than 30 days old
        if (click.getClickedAt().isBefore(LocalDateTime.now().minusDays(30))) {
            throw new BusinessRuleException("Attribution window exceeded (30 days)");
        }

        // 5. the type must match the campaign model
        if (!typeMatches(campaign.payoutModel(), request.type())) {
            throw new BusinessRuleException("Type does not match the campaign payout model");
        }

        // 6. reserve the money (locks the budget row)
        BigDecimal amount = commissionService.amountFor(campaign, request.orderAmount());
        if (!budgetService.reserve(campaign, amount)) {
            throw new BusinessRuleException("Campaign budget is exhausted");
        }

        // 7. save the conversion and its commission (EN_ATTENTE)
        Conversion conversion = conversionRepository.save(new Conversion(advertiserId, campaign.id(),
                click.getId(), request.orderId(), request.type()));
        commissionService.createForConversion(participation, campaign.id(), conversion.getId(), amount);

        log.info("Conversion {} created for campaign {}", conversion.getId(), campaign.id());
        return new Result(conversionMapper.toResponse(conversion), true);
    }

    private boolean typeMatches(String payoutModel, Conversion.Type type) {
        return switch (payoutModel) {
            case "CPL" -> type == Conversion.Type.LEAD;
            case "CPA_FIXED", "CPA_PERCENT" -> type == Conversion.Type.SALE;
            default -> false;
        };
    }
}