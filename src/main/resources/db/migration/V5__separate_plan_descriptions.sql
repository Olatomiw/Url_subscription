CREATE TABLE plan_descriptions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    status VARCHAR(255) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NULL,
    created_by VARCHAR(200) NULL,
    updated_at DATETIME(6) NULL,
    updated_by VARCHAR(200) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    description VARCHAR(500) NULL,
    plan_fk BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_plan_descriptions_plan FOREIGN KEY (plan_fk)
        REFERENCES plans (id),
    INDEX idx_plan_descriptions_plan (plan_fk)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO plan_descriptions (
    created_at,
    created_by,
    updated_at,
    updated_by,
    description,
    plan_fk
)
SELECT
    created_at,
    created_by,
    updated_at,
    updated_by,
    description,
    id
FROM plans
WHERE description IS NOT NULL;

ALTER TABLE plans
    DROP COLUMN description;
