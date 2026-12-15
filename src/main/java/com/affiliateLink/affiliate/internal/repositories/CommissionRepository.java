package com.affiliateLink.affiliate.internal.repositories;

import com.affiliateLink.affiliate.internal.entities.Commission;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CommissionRepository extends JpaRepository<Commission, Long> {


    // locks the row, so two decisions at once can't both give the money back
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Commission m where m.id = :id")
    Optional<Commission> findForUpdate(@Param("id") Long id);

    Page<Commission> findByPublisherId(Long publisherId, Pageable pageable);
}
