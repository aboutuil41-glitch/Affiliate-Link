package com.affiliateLink.affiliate.internal.entities;

import com.affiliateLink.common.exception.BusinessRuleException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "commissions")
@Getter
@NoArgsConstructor
public class Commission {

    public enum Status { EN_ATTENTE, VALIDEE, REFUSEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "publisher_id", nullable = false)
    private Long publisherId;

    @Column(name = "participation_id", nullable = false)
    private Long participationId;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @Column(name = "click_id")
    private Long clickId;

    @Column(name = "conversion_id")
    private Long conversionId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.EN_ATTENTE;

    private String reason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Commission(Long publisherId, Long participationId, Long campaignId,
                      Long clickId, Long conversionId, BigDecimal amount) {
        this.publisherId = publisherId;
        this.participationId = participationId;
        this.campaignId = campaignId;
        this.clickId = clickId;
        this.conversionId = conversionId;
        this.amount = amount;
    }

    public void validate() {
        requirePending();
        this.status = Status.VALIDEE;
    }

    public void refuse(String reason) {
        requirePending();
        this.status = Status.REFUSEE;
        this.reason = reason;
    }

    private void requirePending() {
        if (status != Status.EN_ATTENTE) {
            throw new BusinessRuleException("Commission is already " + status + ", it can't change anymore");
        }
    }
}