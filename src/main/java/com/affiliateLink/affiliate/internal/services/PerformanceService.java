package com.affiliateLink.affiliate.internal.services;

import com.affiliateLink.affiliate.internal.dto.PerformanceResponse;
import com.affiliateLink.affiliate.internal.entities.Commission;
import com.affiliateLink.affiliate.internal.entities.Participation;
import com.affiliateLink.affiliate.internal.repositories.*;
import com.affiliateLink.common.exception.ForbiddenException;
import com.affiliateLink.offer.CampaignInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PerformanceService {

    private final ParticipationRepository participationRepository;
    private final ClickRepository clickRepository;
    private final ConversionRepository conversionRepository;
    private final CommissionRepository commissionRepository;
    private final Checker checker;

    public PerformanceService(ParticipationRepository participationRepository, ClickRepository clickRepository, ConversionRepository conversionRepository, CommissionRepository commissionRepository, Checker checker) {
        this.participationRepository = participationRepository;
        this.clickRepository = clickRepository;
        this.conversionRepository = conversionRepository;
        this.commissionRepository = commissionRepository;
        this.checker = checker;
    }

    // Publisher: one line per participation
    public Page<PerformanceResponse> forPublisher(String subject, Pageable pageable) {
        Long publisherId = checker.idOf(subject);
        Page<Participation> page = participationRepository.findByPublisherId(publisherId, pageable);
        List<Long> ids = page.getContent().stream().map(Participation::getId).toList();
        if (ids.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, page.getTotalElements());
        }

        Map<Long, StatProjections.ClickStat> clicks = clickMap(clickRepository.statsByParticipation(ids));
        Map<Long, Long> conversions = countMap(conversionRepository.countByParticipation(ids));
        Map<Long, Map<Commission.Status, BigDecimal>> amounts =
                amountMap(commissionRepository.amountsByParticipation(ids));

        return page.map(p -> build(p.getCampaignId(), p.getId(), clicks.get(p.getId()),
                conversions.get(p.getId()), amounts.get(p.getId()), null));
    }

    // Advertiser: one line per campaign
    public Page<PerformanceResponse> forAdvertiser(String subject, Pageable pageable) {
        Long advertiserId = checker.idOf(subject);
        List<Long> all = checker.campaignIdsOf(advertiserId);

        int from = (int) Math.min(pageable.getOffset(), all.size());
        int to = Math.min(from + pageable.getPageSize(), all.size());
        return new PageImpl<>(forCampaignIds(all.subList(from, to)), pageable, all.size());
    }

    // One campaign, only for its owner
    public PerformanceResponse forCampaign(Long campaignId, String subject) {
        Long advertiserId = checker.idOf(subject);
        CampaignInfo campaign = checker.requireCampaign(campaignId);
        if (!campaign.advertiserId().equals(advertiserId)) {
            throw new ForbiddenException("This is not your campaign");
        }
        return forCampaignIds(List.of(campaignId)).get(0);
    }

    private List<PerformanceResponse> forCampaignIds(List<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<Long, StatProjections.ClickStat> clicks = clickMap(clickRepository.statsByCampaign(ids));
        Map<Long, Long> conversions = countMap(conversionRepository.countByCampaign(ids));
        Map<Long, Map<Commission.Status, BigDecimal>> amounts =
                amountMap(commissionRepository.amountsByCampaign(ids));

        return ids.stream()
                .map(id -> build(id, null, clicks.get(id), conversions.get(id), amounts.get(id),
                        checker.requireCampaign(id).budget()))
                .toList();
    }

    private PerformanceResponse build(Long campaignId, Long participationId,
                                      StatProjections.ClickStat click, Long conversions,
                                      Map<Commission.Status, BigDecimal> amounts, BigDecimal budget) {
        long total = click == null ? 0 : click.getTotal();
        long billable = click == null ? 0 : click.getBillable();

        Map<Commission.Status, BigDecimal> earnings = new EnumMap<>(Commission.Status.class);
        for (Commission.Status status : Commission.Status.values()) {
            earnings.put(status, amounts == null ? BigDecimal.ZERO
                    : amounts.getOrDefault(status, BigDecimal.ZERO));
        }
        BigDecimal counted = earnings.get(Commission.Status.EN_ATTENTE)
                .add(earnings.get(Commission.Status.VALIDEE));

        return new PerformanceResponse(campaignId, participationId, total, billable, total - billable,
                conversions == null ? 0 : conversions, earnings, counted, budget);
    }

    private Map<Long, StatProjections.ClickStat> clickMap(List<StatProjections.ClickStat> list) {
        Map<Long, StatProjections.ClickStat> map = new HashMap<>();
        list.forEach(s -> map.put(s.getOwnerId(), s));
        return map;
    }

    private Map<Long, Long> countMap(List<StatProjections.CountStat> list) {
        Map<Long, Long> map = new HashMap<>();
        list.forEach(s -> map.put(s.getOwnerId(), s.getTotal()));
        return map;
    }

    private Map<Long, Map<Commission.Status, BigDecimal>> amountMap(List<StatProjections.AmountStat> list) {
        Map<Long, Map<Commission.Status, BigDecimal>> map = new HashMap<>();
        for (StatProjections.AmountStat s : list) {
            map.computeIfAbsent(s.getOwnerId(), k -> new EnumMap<>(Commission.Status.class))
                    .put(s.getStatus(), s.getTotal());
        }
        return map;
    }
}