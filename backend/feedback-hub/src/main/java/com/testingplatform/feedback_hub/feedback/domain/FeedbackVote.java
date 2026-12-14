package com.testingplatform.feedback_hub.feedback.domain;

import com.testingplatform.feedback_hub.common.audit.BaseEntity;
import com.testingplatform.feedback_hub.user.domain.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(
        name = "feedback_votes",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_feedback_vote_feedback_user",
                        columnNames = {"feedback_id", "user_id"}
                )
        }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackVote extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "feedback_id", nullable = false)
    private Feedback feedback;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}