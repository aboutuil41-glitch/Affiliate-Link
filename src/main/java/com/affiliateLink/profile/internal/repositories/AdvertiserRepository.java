package com.affiliateLink.profile.internal.repositories;

import com.affiliateLink.profile.internal.entities.Advertiser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdvertiserRepository extends JpaRepository<Advertiser, Long> {
    Optional<Advertiser> findByEmail(String email);
}
