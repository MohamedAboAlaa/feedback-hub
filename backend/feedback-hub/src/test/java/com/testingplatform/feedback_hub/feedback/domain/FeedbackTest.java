package com.testingplatform.feedback_hub.feedback.domain;

import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Feedback Entity Unit Tests")
class FeedbackTest {

    private User tester() {
        return User.builder().email("t@e.com").password("p").fullName("Tester").role(Role.USER).points(0).build();
    }

    private Project project() {
        return Project.builder()
                .title("P").description("D").liveUrl("https://x.com")
                .status(ProjectStatus.ACTIVE).developer(tester()).build();
    }

    @Test
    @DisplayName("builder should populate fields with default status OPEN")
    void builderShouldPopulateFieldsWithDefaultStatus() {
        Feedback fb = Feedback.builder()
                .title("Bug title")
                .description("A detailed bug description")
                .feedbackType(FeedbackType.BUG)
                .project(project())
                .tester(tester())
                .build();

        assertThat(fb.getTitle()).isEqualTo("Bug title");
        assertThat(fb.getDescription()).isEqualTo("A detailed bug description");
        assertThat(fb.getFeedbackType()).isEqualTo(FeedbackType.BUG);
        assertThat(fb.getStatus()).isEqualTo(FeedbackStatus.OPEN); // @Builder.Default
        assertThat(fb.getRejectionReason()).isNull();
    }

    @Test
    @DisplayName("builder should allow overriding default status")
    void builderShouldAllowOverridingStatus() {
        Feedback fb = Feedback.builder()
                .title("T").description("D").feedbackType(FeedbackType.GENERAL)
                .status(FeedbackStatus.RESOLVED)
                .project(project()).tester(tester()).build();

        assertThat(fb.getStatus()).isEqualTo(FeedbackStatus.RESOLVED);
    }

    @Test
    @DisplayName("no-args constructor should keep default status OPEN")
    void noArgsConstructorShouldKeepDefaultStatus() {
        Feedback fb = new Feedback();

        assertThat(fb.getStatus()).isEqualTo(FeedbackStatus.OPEN);
        assertThat(fb.getTitle()).isNull();
    }

    @Test
    @DisplayName("FeedbackStatus enum should have expected values")
    void feedbackStatusShouldHaveExpectedValues() {
        assertThat(FeedbackStatus.values())
                .containsExactly(FeedbackStatus.OPEN, FeedbackStatus.IN_PROGRESS,
                        FeedbackStatus.RESOLVED, FeedbackStatus.REJECTED);
    }

    @Test
    @DisplayName("FeedbackType enum should have expected values")
    void feedbackTypeShouldHaveExpectedValues() {
        assertThat(FeedbackType.values()).containsExactly(
                FeedbackType.BUG, FeedbackType.UI_UX, FeedbackType.FEATURE_REQUEST,
                FeedbackType.PERFORMANCE, FeedbackType.GENERAL);
    }
}