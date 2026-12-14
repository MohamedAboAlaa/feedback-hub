CREATE TABLE feedback_votes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    public_id VARCHAR(36) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NULL,
    created_by VARCHAR(255) NOT NULL,
    updated_by VARCHAR(255) NULL,
    feedback_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,

    CONSTRAINT pk_feedback_votes PRIMARY KEY (id),
    CONSTRAINT uk_feedback_votes_public_id UNIQUE (public_id),
    CONSTRAINT uk_feedback_vote_feedback_user UNIQUE (feedback_id, user_id),
    CONSTRAINT fk_feedback_votes_feedback
        FOREIGN KEY (feedback_id) REFERENCES feedbacks(id),
    CONSTRAINT fk_feedback_votes_user
        FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;