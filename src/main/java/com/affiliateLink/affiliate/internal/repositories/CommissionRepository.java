package com.affiliateLink.affiliate.internal.repositories;

import com.affiliateLink.affiliate.internal.entities.Commission;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CommissionRepository extends JpaRepository<Commission, Long> {


    // locks the row, so two decisions at once can't both give the money back
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Commission m where m.id = :id")
    Optional<Commission> findForUpdate(@Param("id") Long id);

    Page<Commission> findByPublisherId(Long publisherId, Pageable pageable);

    @Query("select m.participationId as ownerId, m.status as status, sum(m.amount) as total " +
            "from Commission m where m.participationId in :ids group by m.participationId, m.status")
    List<StatProjections.AmountStat> amountsByParticipation(@Param("ids") Collection<Long> ids);

    @Query("select m.campaignId as ownerId, m.status as status, sum(m.amount) as total " +
            "from Commission m where m.campaignId in :ids group by m.campaignId, m.status")
    List<StatProjections.AmountStat> amountsByCampaign(@Param("ids") Collection<Long> ids);
}
