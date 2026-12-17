package com.testingplatform.feedback_hub.feedback.domain;

import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FeedbackVote Entity Unit Tests")
class FeedbackVoteTest {

    @Test
    @DisplayName("builder should populate feedback and user")
    void builderShouldPopulateFields() {
        Feedback fb = new Feedback();
        User u = User.builder().email("u@e.com").password("p").fullName("U").role(Role.USER).points(0).build();

        FeedbackVote vote = FeedbackVote.builder()
                .feedback(fb)
                .user(u)
                .build();

        assertThat(vote.getFeedback()).isSameAs(fb);
        assertThat(vote.getUser()).isSameAs(u);
    }

    @Test
    @DisplayName("no-args constructor should leave fields null")
    void noArgsConstructorShouldLeaveFieldsNull() {
        FeedbackVote vote = new FeedbackVote();

        assertThat(vote.getFeedback()).isNull();
        assertThat(vote.getUser()).isNull();
    }
}