ALTER TABLE travelers RENAME TO explorers;
ALTER TABLE traveler_labels RENAME TO explorer_labels;

ALTER TABLE explorer_labels RENAME COLUMN traveler_id TO explorer_id;
ALTER TABLE mission_assignments RENAME COLUMN traveler_id TO explorer_id;

ALTER TABLE explorers RENAME CONSTRAINT travelers_pkey TO explorers_pkey;
ALTER TABLE explorers RENAME CONSTRAINT chk_travelers_total_miles TO chk_explorers_total_miles;
ALTER TABLE explorers RENAME CONSTRAINT chk_travelers_tickets_balance TO chk_explorers_tickets_balance;

ALTER TABLE explorer_labels RENAME CONSTRAINT traveler_labels_pkey TO explorer_labels_pkey;
ALTER TABLE explorer_labels RENAME CONSTRAINT fk_traveler_labels_traveler TO fk_explorer_labels_explorer;
ALTER TABLE explorer_labels RENAME CONSTRAINT fk_traveler_labels_label TO fk_explorer_labels_label;
ALTER TABLE mission_assignments RENAME CONSTRAINT fk_mission_assignments_traveler TO fk_mission_assignments_explorer;

ALTER INDEX idx_traveler_labels_label_id RENAME TO idx_explorer_labels_label_id;
ALTER INDEX idx_mission_assignments_traveler_status RENAME TO idx_mission_assignments_explorer_status;
ALTER SEQUENCE travelers_id_seq RENAME TO explorers_id_seq;
