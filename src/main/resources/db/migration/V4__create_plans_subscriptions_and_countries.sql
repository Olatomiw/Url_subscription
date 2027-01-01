CREATE TABLE countries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    status VARCHAR(255) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NULL,
    created_by VARCHAR(200) NULL,
    updated_at DATETIME(6) NULL,
    updated_by VARCHAR(200) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(2) NOT NULL,
    capital VARCHAR(100) NOT NULL,
    region VARCHAR(50) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_countries_code UNIQUE (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE plans (
    id BIGINT NOT NULL AUTO_INCREMENT,
    status VARCHAR(255) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NULL,
    created_by VARCHAR(200) NULL,
    updated_at DATETIME(6) NULL,
    updated_by VARCHAR(200) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500) NULL,
    price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    is_free BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    CONSTRAINT uk_plans_name UNIQUE (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE subscriptions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    status VARCHAR(255) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NULL,
    created_by VARCHAR(200) NULL,
    updated_at DATETIME(6) NULL,
    updated_by VARCHAR(200) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    user_fk BIGINT NOT NULL,
    plan_fk BIGINT NOT NULL,
    start_date DATETIME(6) NOT NULL,
    end_date DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_subscriptions_user FOREIGN KEY (user_fk)
        REFERENCES users (id),
    CONSTRAINT fk_subscriptions_plan FOREIGN KEY (plan_fk)
        REFERENCES plans (id),
    INDEX idx_subscriptions_user (user_fk),
    INDEX idx_subscriptions_plan (plan_fk)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

ALTER TABLE link_clicks
    DROP COLUMN country_code,
    ADD COLUMN country_fk BIGINT NULL,
    ADD CONSTRAINT fk_link_clicks_country FOREIGN KEY (country_fk)
        REFERENCES countries (id),
    ADD INDEX idx_link_clicks_country (country_fk);
