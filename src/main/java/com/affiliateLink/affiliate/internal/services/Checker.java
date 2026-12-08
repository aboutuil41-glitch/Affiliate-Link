package com.affiliateLink.affiliate.internal.services;

import com.affiliateLink.common.exception.BusinessRuleException;
import com.affiliateLink.common.exception.ResourceNotFoundException;
import com.affiliateLink.profile.ProfileApi;
import org.springframework.stereotype.Service;


@Service
public class Checker {
    private final ProfileApi profileApi;

    Checker(ProfileApi profileApi) {
        this.profileApi = profileApi;
    }

    public Long checkPublisher(String subject){
        Long id;
        id = Long.valueOf(subject);

        requireActive(id);
        return id;
    }

    void requireActive(Long advertiserId) {
        if (!profileApi.isPublisherActive(advertiserId)) {
            throw new BusinessRuleException("Publisher is not active: " + advertiserId);
        }
    }
}

