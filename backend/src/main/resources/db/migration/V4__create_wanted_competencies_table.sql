CREATE TABLE IF NOT EXISTS wanted_competencies (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    description TEXT,
    difficulty VARCHAR(30) NOT NULL,
    demand VARCHAR(30) NOT NULL,
    estimated_time INTEGER,
    time_unit VARCHAR(20),
    category_id BIGINT,
    user_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_wanted_comp_category_name UNIQUE (category_id, name),
    CONSTRAINT chk_wanted_comp_estimated_time_positive
        CHECK (estimated_time IS NULL OR estimated_time > 0)
);

CREATE UNIQUE INDEX idx_wanted_comp_user_lower_name
    ON wanted_competencies (user_id, lower(name));

--     id BIGINT, PK
-- name VARCHAR(120)
-- description TEXT, nullable
-- difficulty VARCHAR(30)
-- demand VARCHAR(30)
-- estimated_time INTEGER
-- time_unit VARCHAR(20)
-- category_id BIGINT, FK
-- user_id BIGINT, FK
-- created_at TIMESTAMP
-- updated_at TIMESTAMP