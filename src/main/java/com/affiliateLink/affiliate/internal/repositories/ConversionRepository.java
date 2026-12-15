package com.affiliateLink.affiliate.internal.repositories;

import com.affiliateLink.affiliate.internal.entities.Conversion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ConversionRepository extends JpaRepository<Conversion, Long> {
    Optional<Conversion> findByAdvertiserIdAndOrderId(Long advertiserId, String orderId);

    @Query("select c.participationId as ownerId, count(v) as total " +
            "from Conversion v, Click c where v.clickId = c.id and c.participationId in :ids " +
            "group by c.participationId")
    List<StatProjections.CountStat> countByParticipation(@Param("ids") Collection<Long> ids);

    @Query("select v.campaignId as ownerId, count(v) as total " +
            "from Conversion v where v.campaignId in :ids group by v.campaignId")
    List<StatProjections.CountStat> countByCampaign(@Param("ids") Collection<Long> ids);
}