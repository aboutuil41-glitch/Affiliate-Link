CREATE TABLE refresh_tokens (
                                id         BIGINT AUTO_INCREMENT PRIMARY KEY,
                                token_hash VARCHAR(64)  NOT NULL,
                                family_id  VARCHAR(36)  NOT NULL,
                                subject    VARCHAR(100) NOT NULL,
                                role       VARCHAR(20)  NOT NULL,
                                expires_at DATETIME(6)  NOT NULL,
                                revoked_at DATETIME(6)  NULL,
                                created_at DATETIME(6)  NOT NULL,
                                CONSTRAINT uq_refresh_token_hash UNIQUE (token_hash)
);