package com.testingplatform.feedback_hub.feedback;

import com.testingplatform.feedback_hub.feedback.domain.Feedback;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    @EntityGraph(attributePaths = {"project", "tester"})
    Optional<Feedback> findByPublicId(String publicId);

    @EntityGraph(attributePaths = {"project", "tester"})
    Page<Feedback> findByProjectPublicId(String projectPublicId, Pageable pageable);

    @EntityGraph(attributePaths = {"project", "tester"})
    Page<Feedback> findByProjectPublicIdAndStatus(String projectPublicId, FeedbackStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"project", "tester"})
    Page<Feedback> findByTesterPublicId(String testerPublicId, Pageable pageable);

    void deleteByPublicId(String publicId);
}
