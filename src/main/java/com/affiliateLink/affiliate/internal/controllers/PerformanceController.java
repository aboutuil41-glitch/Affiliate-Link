package com.affiliateLink.affiliate.internal.controllers;

import com.affiliateLink.affiliate.internal.dto.CommissionResponse;
import com.affiliateLink.affiliate.internal.dto.PerformanceResponse;
import com.affiliateLink.affiliate.internal.services.CommissionService;
import com.affiliateLink.affiliate.internal.services.PerformanceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class PerformanceController {

    private final PerformanceService performanceService;
    private final CommissionService commissionService;

    public PerformanceController(PerformanceService performanceService,
                                 CommissionService commissionService) {
        this.performanceService = performanceService;
        this.commissionService = commissionService;
    }

    @GetMapping("/publishers/me/performance")
    public Page<PerformanceResponse> publisherPerformance(Authentication authentication, Pageable pageable) {
        return performanceService.forPublisher(authentication.getName(), pageable);
    }

    @GetMapping("/publishers/me/commissions")
    public Page<CommissionResponse> publisherCommissions(Authentication authentication, Pageable pageable) {
        return commissionService.listForPublisher(authentication.getName(), pageable);
    }

    @GetMapping("/advertisers/me/performance")
    public Page<PerformanceResponse> advertiserPerformance(Authentication authentication, Pageable pageable) {
        return performanceService.forAdvertiser(authentication.getName(), pageable);
    }

    @GetMapping("/campaigns/{id}/performance")
    public PerformanceResponse campaignPerformance(@PathVariable Long id, Authentication authentication) {
        return performanceService.forCampaign(id, authentication.getName());
    }
}