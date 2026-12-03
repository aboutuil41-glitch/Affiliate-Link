package com.affiliateLink.profile.internal.dto;

import com.affiliateLink.profile.internal.entities.Profile;
import com.affiliateLink.profile.internal.entities.Publisher;

import java.time.LocalDate;

    public record PublisherResponse(
            String email,
            String password,
            Profile.Status status,
            LocalDate createdAt,
            String firstName,
            String lastName,
            Publisher.Niche niche,
            String bio,
            String country
    ) {
    public static PublisherResponse from(Publisher p){
        return new PublisherResponse(
                p.getEmail(), p.getPassword(), p.getStatus(), p.getCreatedAt(),
                p.getFirstName(), p.getLastName(), p.getNiche(),
                p.getBio(), p.getCountry());
    }
}

