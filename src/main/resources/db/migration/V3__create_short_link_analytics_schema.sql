CREATE TABLE short_links (
    id BIGINT NOT NULL AUTO_INCREMENT,
    status VARCHAR(255) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NULL,
    created_by VARCHAR(200) NULL,
    updated_at DATETIME(6) NULL,
    updated_by VARCHAR(200) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    original_url VARCHAR(2048) NOT NULL,
    short_code VARCHAR(20) NOT NULL,
    owner_fk BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_short_links_short_code UNIQUE (short_code),
    CONSTRAINT fk_short_links_owner FOREIGN KEY (owner_fk)
        REFERENCES users (id),
    INDEX idx_short_links_owner (owner_fk)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE link_clicks (
    id BIGINT NOT NULL AUTO_INCREMENT,
    status VARCHAR(255) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NULL,
    created_by VARCHAR(200) NULL,
    updated_at DATETIME(6) NULL,
    updated_by VARCHAR(200) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    short_link_fk BIGINT NOT NULL,
    referrer VARCHAR(2048) NULL,
    ip_address VARCHAR(45) NULL,
    user_agent VARCHAR(512) NULL,
    country_code VARCHAR(2) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_link_clicks_short_link FOREIGN KEY (short_link_fk)
        REFERENCES short_links (id),
    INDEX idx_link_clicks_link_created_at (short_link_fk, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
