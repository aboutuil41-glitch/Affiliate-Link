CREATE TABLE campaign_budgets (
                                  campaign_id BIGINT        NOT NULL PRIMARY KEY,
                                  total       DECIMAL(12,2) NOT NULL,
                                  spent       DECIMAL(12,2) NOT NULL DEFAULT 0
);

CREATE TABLE commissions (
                             id               BIGINT AUTO_INCREMENT PRIMARY KEY,
                             publisher_id     BIGINT        NOT NULL,
                             participation_id BIGINT        NOT NULL,
                             campaign_id      BIGINT        NOT NULL,
                             click_id         BIGINT        NULL,
                             conversion_id    BIGINT        NULL,
                             amount           DECIMAL(12,2) NOT NULL,
                             status           VARCHAR(20)   NOT NULL,
                             reason           VARCHAR(255)  NULL,
                             created_at       DATETIME(6)   NOT NULL,
                             CONSTRAINT uq_commission_click UNIQUE (click_id),
                             CONSTRAINT uq_commission_conversion UNIQUE (conversion_id),
                             CONSTRAINT fk_commission_participation FOREIGN KEY (participation_id) REFERENCES participations (id),
                             CONSTRAINT fk_commission_click FOREIGN KEY (click_id) REFERENCES clicks (id),
                             CONSTRAINT fk_commission_conversion FOREIGN KEY (conversion_id) REFERENCES conversions (id)
);