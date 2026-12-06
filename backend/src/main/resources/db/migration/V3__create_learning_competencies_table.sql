CREATE TABLE IF NOT EXISTS learning_competencies (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    description TEXT,
    proficiency VARCHAR(30) NOT NULL,
    demand VARCHAR(30) NOT NULL,
    certifications INTEGER DEFAULT 0,
    projects INTEGER DEFAULT 0,
    courses INTEGER DEFAULT 0,
    category_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_learning_comp_category_name UNIQUE (category_id, name),
    CONSTRAINT chk_learning_comp_counts_non_negative
        CHECK (certifications >= 0 AND projects >= 0 AND courses >= 0)
);

CREATE UNIQUE INDEX idx_competency_table1_user_lower_name
    ON learning_competencies (user_id, lower(name));

--     id BIGINT, PK
-- name VARCHAR(120)
-- description TEXT, nullable
-- proficiency VARCHAR(30)
-- demand VARCHAR(30)
-- certifications INTEGER, default 0
-- projects INTEGER, default 0
-- courses INTEGER, default 0
-- category_id BIGINT, FK
-- user_id BIGINT, FK
-- created_at TIMESTAMP
-- updated_at TIMESTAMP