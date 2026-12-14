package com.testingplatform.feedback_hub.feedback.repository;

import com.testingplatform.feedback_hub.feedback.domain.FeedbackPointAward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackPointAwardRepository extends JpaRepository<FeedbackPointAward, Long> {
}