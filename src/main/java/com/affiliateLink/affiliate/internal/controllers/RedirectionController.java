package com.affiliateLink.affiliate.internal.controllers;

import com.affiliateLink.affiliate.internal.services.TrackingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class RedirectionController {

    private final TrackingService trackingService;

    public RedirectionController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping("/r/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code, HttpServletRequest request) {
        String url = trackingService.trackClick(code, request.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(url)).build();
    }
}