ALTER TABLE projects MODIFY COLUMN status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE';

CREATE INDEX idx_feedbacks_tester ON feedbacks(tester_id);