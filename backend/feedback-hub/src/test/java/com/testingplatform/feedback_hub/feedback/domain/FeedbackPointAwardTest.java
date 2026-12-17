package com.testingplatform.feedback_hub.feedback.domain;

import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FeedbackPointAward Entity Unit Tests")
class FeedbackPointAwardTest {

    @Test
    @DisplayName("builder should populate all fields")
    void builderShouldPopulateFields() {
        Feedback fb = new Feedback();
        User tester = User.builder().email("t@e.com").password("p").fullName("T").role(Role.USER).points(0).build();

        FeedbackPointAward award = FeedbackPointAward.builder()
                .pointsAwarded(10)
                .feedback(fb)
                .tester(tester)
                .build();

        assertThat(award.getPointsAwarded()).isEqualTo(10);
        assertThat(award.getFeedback()).isSameAs(fb);
        assertThat(award.getTester()).isSameAs(tester);
    }

    @Test
    @DisplayName("no-args constructor should leave fields at defaults")
    void noArgsConstructorShouldLeaveDefaults() {
        FeedbackPointAward award = new FeedbackPointAward();

        assertThat(award.getPointsAwarded()).isZero();
        assertThat(award.getFeedback()).isNull();
        assertThat(award.getTester()).isNull();
    }
}