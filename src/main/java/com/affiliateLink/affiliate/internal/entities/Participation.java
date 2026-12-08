package com.affiliateLink.affiliate.internal.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "participations")
@Getter
@NoArgsConstructor
public class Participation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "publisher_id", nullable = false)
    private Long publisherId;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Participation(Long publisherId, Long campaignId, String code) {
        this.publisherId = publisherId;
        this.campaignId = campaignId;
        this.code = code;
        this.createdAt = LocalDateTime.now();
    }
}