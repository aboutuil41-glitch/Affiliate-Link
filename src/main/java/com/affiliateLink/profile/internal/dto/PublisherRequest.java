package com.affiliateLink.profile.internal.dto;

import com.affiliateLink.profile.internal.entities.Publisher;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PublisherRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String password,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull Publisher.Niche niche,
        String bio,
        @NotBlank String country
        ){}
