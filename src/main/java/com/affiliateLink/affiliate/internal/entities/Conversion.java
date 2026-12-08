package com.affiliateLink.affiliate.internal.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "conversions")
@Getter
@NoArgsConstructor
public class Conversion {

    public enum Type { LEAD, SALE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "advertiser_id", nullable = false)
    private Long advertiserId;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @Column(name = "click_id", nullable = false)
    private Long clickId;

    @Column(name = "order_id", nullable = false, length = 100)
    private String orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Conversion(Long advertiserId, Long campaignId, Long clickId, String orderId, Type type) {
        this.advertiserId = advertiserId;
        this.campaignId = campaignId;
        this.clickId = clickId;
        this.orderId = orderId;
        this.type = type;
        this.createdAt = LocalDateTime.now();
    }
}