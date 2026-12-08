package com.affiliateLink.affiliate.internal.entities;

import com.affiliateLink.common.exception.ResourceNotFoundException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "clicks")
@Getter
@NoArgsConstructor
public class Click {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "participation_id", nullable = false)
    private Long participationId;

    @Column(name = "click_id", nullable = false, unique = true, length = 36)
    private String clickId;

    @Column(name = "ip_hash", nullable = false, length = 64)
    private String ipHash;

    @Column(nullable = false)
    private boolean billable;

    @Column(name = "clicked_at", nullable = false)
    private LocalDateTime clickedAt;

    public Click(Long participationId, String clickId, String ipHash, boolean billable) {
        this.participationId = participationId;
        this.clickId = clickId;
        this.ipHash = ipHash;
        this.billable = billable;
        this.clickedAt = LocalDateTime.now();
    }
}
