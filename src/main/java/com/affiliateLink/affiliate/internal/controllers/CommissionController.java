package com.affiliateLink.affiliate.internal.controllers;

import com.affiliateLink.affiliate.internal.dto.CommissionResponse;
import com.affiliateLink.affiliate.internal.dto.DecisionRequest;
import com.affiliateLink.affiliate.internal.services.CommissionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/commissions")
public class CommissionController {

    private final CommissionService commissionService;

    public CommissionController(CommissionService commissionService) {
        this.commissionService = commissionService;
    }

    @PatchMapping("/{id}")
    public CommissionResponse decide(@PathVariable Long id,
                                     @Valid @RequestBody DecisionRequest request,
                                     Authentication authentication) {
        return commissionService.decide(id, request, authentication.getName());
    }
}