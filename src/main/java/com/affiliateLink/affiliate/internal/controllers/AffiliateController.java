package com.affiliateLink.affiliate.internal.controllers;


import com.affiliateLink.affiliate.internal.services.Checker;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class AffiliateController {
    private final Checker checker;

    public AffiliateController(Checker checker) {
        this.checker = checker;
    }

    @GetMapping
    public Long checkPublisher(Authentication authentication){
        return checker.checkPublisher(authentication.getName());
    }
}
