package com.affiliateLink.affiliate.internal.services;

import com.affiliateLink.affiliate.internal.entities.Click;
import com.affiliateLink.affiliate.internal.entities.Commission;
import com.affiliateLink.affiliate.internal.entities.Participation;
import com.affiliateLink.affiliate.internal.repositories.CommissionRepository;
import com.affiliateLink.common.exception.BadRequestException;
import com.affiliateLink.offer.CampaignInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CommissionService {

    private static final Logger log = LoggerFactory.getLogger(CommissionService.class);
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final CommissionRepository commissionRepository;
    private final BudgetService budgetService;

    public CommissionService(CommissionRepository commissionRepository, BudgetService budgetService) {
        this.commissionRepository = commissionRepository;
        this.budgetService = budgetService;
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
    }

    // CPL and CPA: the budget was already reserved by the caller
    public void createForConversion(Participation participation, Long campaignId,
                                    Long conversionId, BigDecimal amount) {
        commissionRepository.save(new Commission(participation.getPublisherId(), participation.getId(),
                campaignId, null, conversionId, amount));
    }
}