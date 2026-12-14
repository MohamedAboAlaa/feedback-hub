package com.testingplatform.feedback_hub.feedback.repository;

import com.testingplatform.feedback_hub.feedback.domain.FeedbackVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface FeedbackVoteRepository extends JpaRepository<FeedbackVote, Long> {
    Optional<FeedbackVote> findByFeedbackIdAndUserId(Long feedbackId, Long userId);

    long countByFeedbackId(Long feedbackId);

    @Query("""
        SELECT v.feedback.id, COUNT(v.id)
        FROM FeedbackVote v
        WHERE v.feedback.id IN :feedbackIds
        GROUP BY v.feedback.id
        """)
    List<Object[]> countVotesByFeedbackIds(@Param("feedbackIds") List<Long> feedbackIds);

    @Query("""
        SELECT v.feedback.id
        FROM FeedbackVote v
        WHERE v.feedback.id IN :feedbackIds
          AND v.user.id = :userId
        """)
    Set<Long> findVotedFeedbackIdsByUser(@Param("feedbackIds") List<Long> feedbackIds,
                                         @Param("userId") Long userId);
}
