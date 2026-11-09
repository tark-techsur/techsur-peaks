CREATE TABLE travelers (
    id BIGSERIAL PRIMARY KEY,

    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    job_title VARCHAR(150),
    location VARCHAR(150),
    profile_image_url TEXT,
    bio TEXT,

    total_miles INTEGER NOT NULL DEFAULT 0,
    tickets_balance INTEGER NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_travelers_total_miles
        CHECK (total_miles >= 0),

    CONSTRAINT chk_travelers_tickets_balance
        CHECK (tickets_balance >= 0)
);

CREATE TABLE traveler_labels (
    traveler_id BIGINT NOT NULL,
    label_id BIGINT NOT NULL,

    PRIMARY KEY (traveler_id, label_id),

    CONSTRAINT fk_traveler_labels_traveler
        FOREIGN KEY (traveler_id)
        REFERENCES travelers(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_traveler_labels_label
        FOREIGN KEY (label_id)
        REFERENCES labels(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_traveler_labels_label_id
    ON traveler_labels(label_id);