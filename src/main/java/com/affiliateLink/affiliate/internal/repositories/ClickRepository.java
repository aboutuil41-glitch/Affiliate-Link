package com.affiliateLink.affiliate.internal.repositories;

import com.affiliateLink.affiliate.internal.entities.Click;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ClickRepository extends JpaRepository<Click, Long> {
    boolean existsByParticipationIdAndIpHashAndBillableTrueAndClickedAtAfter(
            Long participationId, String ipHash, LocalDateTime after);
    Optional<Click> findByClickId(String clickId);

    @Query("select c.participationId as ownerId, count(c) as total, " +
            "sum(case when c.billable = true then 1 else 0 end) as billable " +
            "from Click c where c.participationId in :ids group by c.participationId")
    List<StatProjections.ClickStat> statsByParticipation(@Param("ids") Collection<Long> ids);

    @Query("select p.campaignId as ownerId, count(c) as total, " +
            "sum(case when c.billable = true then 1 else 0 end) as billable " +
            "from Click c, Participation p where c.participationId = p.id and p.campaignId in :ids " +
            "group by p.campaignId")
    List<StatProjections.ClickStat> statsByCampaign(@Param("ids") Collection<Long> ids);
}