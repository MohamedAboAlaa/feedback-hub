CREATE TABLE feedback_point_awards (
    id BIGINT NOT NULL AUTO_INCREMENT,
    public_id VARCHAR(36) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NULL,
    created_by VARCHAR(255) NOT NULL,
    updated_by VARCHAR(255) NULL,
    points_awarded INT NOT NULL,
    feedback_id BIGINT NOT NULL,
    tester_id BIGINT NOT NULL,

    CONSTRAINT pk_feedback_point_awards PRIMARY KEY (id),
    CONSTRAINT uk_feedback_point_awards_public_id UNIQUE (public_id),
    CONSTRAINT uk_feedback_point_awards_feedback_id UNIQUE (feedback_id),
    CONSTRAINT fk_feedback_point_awards_feedback
        FOREIGN KEY (feedback_id) REFERENCES feedbacks(id),
    CONSTRAINT fk_feedback_point_awards_tester
        FOREIGN KEY (tester_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;