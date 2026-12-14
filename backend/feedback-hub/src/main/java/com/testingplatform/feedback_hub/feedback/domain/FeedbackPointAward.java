package com.testingplatform.feedback_hub.feedback.domain;

import com.testingplatform.feedback_hub.common.audit.BaseEntity;
import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.user.domain.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;
        import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "feedback_point_awards")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackPointAward extends BaseEntity {
    @Column(name = "points_awarded", nullable = false)
    private int pointsAwarded;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feedback_id", unique = true, nullable = false)
    private Feedback feedback;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tester_id", nullable = false)
    private User tester;
}
