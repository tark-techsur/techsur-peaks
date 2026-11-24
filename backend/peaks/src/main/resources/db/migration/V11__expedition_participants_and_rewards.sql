CREATE TABLE mission_participants (
    assignment_id BIGINT NOT NULL REFERENCES mission_assignments(id) ON DELETE CASCADE,
    explorer_id BIGINT NOT NULL REFERENCES explorers(id),
    joined_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    confirmed_at TIMESTAMPTZ,
    completion_comment TEXT,
    PRIMARY KEY (assignment_id, explorer_id),
    CONSTRAINT chk_participant_confirmation CHECK (
        (confirmed_at IS NULL AND completion_comment IS NULL) OR
        (confirmed_at IS NOT NULL AND completion_comment IS NOT NULL AND length(trim(completion_comment)) > 0)
    )
);

CREATE INDEX idx_mission_participants_explorer ON mission_participants(explorer_id);

INSERT INTO mission_participants (assignment_id, explorer_id, joined_at)
SELECT id, explorer_id, accepted_at FROM mission_assignments;

CREATE TABLE mission_rewards (
    assignment_id BIGINT NOT NULL REFERENCES mission_assignments(id),
    explorer_id BIGINT NOT NULL REFERENCES explorers(id),
    miles_awarded INTEGER NOT NULL CHECK (miles_awarded >= 0),
    tickets_awarded INTEGER NOT NULL CHECK (tickets_awarded >= 0),
    awarded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (assignment_id, explorer_id)
);
