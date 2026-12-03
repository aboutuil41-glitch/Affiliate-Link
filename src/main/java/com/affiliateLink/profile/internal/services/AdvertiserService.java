package com.affiliateLink.profile.internal.services;


import com.affiliateLink.common.exception.BusinessRuleException;
import com.affiliateLink.common.exception.ResourceNotFoundException;
import com.affiliateLink.profile.internal.dto.AdvertiserRequest;
import com.affiliateLink.profile.internal.dto.AdvertiserResponse;
import com.affiliateLink.profile.internal.entities.Advertiser;
import com.affiliateLink.profile.internal.repositories.AdvertiserRepository;
import com.affiliateLink.profile.internal.repositories.ProfileRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdvertiserService {
    private final AdvertiserRepository ar;
    private final ProfileRepository pr;
    private final PasswordEncoder passwordEncoder;

    public AdvertiserService(AdvertiserRepository ar, ProfileRepository pr, PasswordEncoder passwordEncoder){
        this.pr = pr;
        this.ar = ar;
        this.passwordEncoder = passwordEncoder;
    }

    public AdvertiserResponse create(AdvertiserRequest request){
        if (pr.existsByEmail(request.email())) {
            throw new BusinessRuleException("Email already in use: " + request.email());
        }

        String hashed = passwordEncoder.encode(request.password());
            Advertiser advertiser = new Advertiser(request.companyName(), request.sector(), request.website(), request.email(), hashed);
        return AdvertiserResponse.from(ar.save(advertiser));
    }

    public List<AdvertiserResponse> getAll(){
        return ar.findAll().stream().map(AdvertiserResponse::from).toList();
    }

    public AdvertiserResponse getById(Long id){
        Advertiser advertiser = ar.findById(id).orElseThrow(() -> new ResourceNotFoundException("Publisher not found: " + id));
        return AdvertiserResponse.from(advertiser);
    }
}
