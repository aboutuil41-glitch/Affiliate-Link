CREATE TABLE clicks (
                        id               BIGINT AUTO_INCREMENT PRIMARY KEY,
                        participation_id BIGINT      NOT NULL,
                        click_id         VARCHAR(36) NOT NULL,
                        ip_hash          VARCHAR(64) NOT NULL,
                        billable         BOOLEAN     NOT NULL,
                        clicked_at       DATETIME(6) NOT NULL,
                        CONSTRAINT uq_click_id UNIQUE (click_id),
                        CONSTRAINT fk_clicks_participation FOREIGN KEY (participation_id) REFERENCES participations (id)
);