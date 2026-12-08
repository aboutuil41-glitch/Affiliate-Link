CREATE TABLE participations (
                                id           BIGINT AUTO_INCREMENT PRIMARY KEY,
                                publisher_id BIGINT      NOT NULL,
                                campaign_id  BIGINT      NOT NULL,
                                code         VARCHAR(20) NOT NULL,
                                active       BOOLEAN     NOT NULL DEFAULT TRUE,
                                created_at   DATETIME(6) NOT NULL,
                                CONSTRAINT uq_participation_code UNIQUE (code),
                                CONSTRAINT uq_participation_once UNIQUE (publisher_id, campaign_id)
);