package com.affiliateLink.affiliate.internal.controllers;


import com.affiliateLink.affiliate.internal.dto.ConversionResponse;
import com.affiliateLink.affiliate.internal.dto.PostbackRequest;
import com.affiliateLink.affiliate.internal.services.ConversionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/postbacks")
public class PostbackController {

    private final ConversionService conversionService;

    public PostbackController(ConversionService conversionService) {
        this.conversionService = conversionService;
    }

    @PostMapping
    public ResponseEntity<ConversionResponse> declare(@Valid @RequestBody PostbackRequest request,
                                                      Authentication authentication) {
        ConversionService.Result result = conversionService.declare(request, authentication.getName());
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.conversion());
    }
}
