package com.affiliateLink.affiliate.internal.services;

import com.affiliateLink.affiliate.internal.dto.CommissionResponse;
import com.affiliateLink.affiliate.internal.dto.DecisionRequest;
import com.affiliateLink.affiliate.internal.entities.Click;
import com.affiliateLink.affiliate.internal.entities.Commission;
import com.affiliateLink.affiliate.internal.entities.Participation;
import com.affiliateLink.affiliate.internal.mappers.CommissionMapper;
import com.affiliateLink.affiliate.internal.repositories.CommissionRepository;
import com.affiliateLink.common.exception.BadRequestException;
import com.affiliateLink.common.exception.ForbiddenException;
import com.affiliateLink.common.exception.ResourceNotFoundException;
import com.affiliateLink.offer.CampaignInfo;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CommissionService {

    private static final Logger log = LoggerFactory.getLogger(CommissionService.class);
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final CommissionRepository commissionRepository;
    private final BudgetService budgetService;
    private final Checker checker;
    private final CommissionMapper commissionMapper;
    private final MeterRegistry meters;

    public CommissionService(CommissionRepository commissionRepository, BudgetService budgetService, Checker checker, CommissionMapper commissionMapper, MeterRegistry meters) {
        this.commissionRepository = commissionRepository;
        this.budgetService = budgetService;
        this.checker = checker;
        this.commissionMapper = commissionMapper;
        this.meters = meters;
    }

    // How much is this result worth?
    public BigDecimal amountFor(CampaignInfo campaign, BigDecimal orderAmount) {
        if (!campaign.payoutModel().equals("CPA_PERCENT")) {
            return campaign.payoutValue();
        }
        if (orderAmount == null) {
            throw new BadRequestException("orderAmount is required for a percentage campaign");
        }
        return orderAmount.multiply(campaign.payoutValue())
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    // CPC: a billable click earns a commission. No budget left? No commission, but the redirect still works.
    public void createForClick(Click click, Participation participation, CampaignInfo campaign) {
        BigDecimal amount = campaign.payoutValue();
        if (!budgetService.reserve(campaign, amount)) {
            log.info("Budget exhausted: no commission for click {}", click.getId());
            return;
        }
        commissionRepository.save(new Commission(participation.getPublisherId(), participation.getId(),
                campaign.id(), click.getId(), null, amount));
        countCreated(campaign);
        log.info("Commission created: {} MAD for campaign {}", amount, campaign.id());
    }

    // CPL and CPA: the budget was already reserved by the caller
    public void createForConversion(Participation participation, CampaignInfo campaign,
                                    Long conversionId, BigDecimal amount) {
        commissionRepository.save(new Commission(participation.getPublisherId(), participation.getId(),
                campaign.id(), null, conversionId, amount));
        countCreated(campaign);
        log.info("Commission created: {} MAD for campaign {}", amount, campaign.id());
    }

    // CPA_FIXED and CPA_PERCENT are both counted as CPA
    private void countCreated(CampaignInfo campaign) {
        meters.counter("affiliate.commissions", "modele", campaign.payoutModel().substring(0, 3)).increment();
    }

    @Transactional
    public CommissionResponse decide(Long id, DecisionRequest request, String subject) {
        Commission commission = commissionRepository.findForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commission not found"));

        Long advertiserId = checker.requireAdvertiser(subject);
        CampaignInfo campaign = checker.requireCampaign(commission.getCampaignId());
        if (!campaign.advertiserId().equals(advertiserId)) {
            log.warn("Advertiser {} tried to decide on a commission of another advertiser", advertiserId);
            throw new ForbiddenException("This is not your campaign");
        }

        if (request.decision() == DecisionRequest.Decision.VALIDER) {
            commission.validate();
        } else {
            if (request.reason() == null || request.reason().isBlank()) {
                throw new BadRequestException("A reason is required to refuse a commission");
            }
            commission.refuse(request.reason().trim());
            budgetService.release(commission.getCampaignId(), commission.getAmount());
        }

        boolean accepted = request.decision() == DecisionRequest.Decision.VALIDER;
        meters.counter("affiliate.commissions.decisions", "decision", accepted ? "validee" : "refusee").increment();
        log.info("Commission {} is now {}", id, commission.getStatus());
        return commissionMapper.toResponse(commission);
    }

    @Transactional(readOnly = true)
    public Page<CommissionResponse> listForPublisher(String subject, Pageable pageable) {
        Long publisherId = checker.idOf(subject);
        return commissionRepository.findByPublisherId(publisherId, pageable)
                .map(commissionMapper::toResponse);
    }
}