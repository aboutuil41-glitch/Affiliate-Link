CREATE TABLE conversions (
                             id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                             advertiser_id BIGINT       NOT NULL,
                             campaign_id   BIGINT       NOT NULL,
                             click_id      BIGINT       NOT NULL,
                             order_id      VARCHAR(100) NOT NULL,
                             type          VARCHAR(10)  NOT NULL,
                             created_at    DATETIME(6)  NOT NULL,
                             CONSTRAINT uq_conversion_order UNIQUE (advertiser_id, order_id),
                             CONSTRAINT fk_conversions_click FOREIGN KEY (click_id) REFERENCES clicks (id)
);