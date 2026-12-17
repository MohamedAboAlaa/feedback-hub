package com.testingplatform.feedback_hub.feedback.dto;

import com.testingplatform.feedback_hub.feedback.domain.Feedback;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackType;
import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FeedbackResponse DTO Unit Tests")
class FeedbackResponseTest {

    @Test
    @DisplayName("fromEntity should map all fields including nested project and tester")
    void fromEntityShouldMapAllFields() {
        LocalDateTime created = LocalDateTime.of(2024, 1, 15, 10, 30);

        User developer = User.builder()
                .email("dev@example.com").password("p").fullName("Dev")
                .role(Role.USER).points(0).build();
        developer.setPublicId("dev-pub");

        User tester = User.builder()
                .email("tester@example.com").password("p").fullName("Tester")
                .role(Role.USER).points(15).build();
        tester.setPublicId("tester-pub");

        Project project = Project.builder()
                .title("My Project").description("A detailed description of the project")
                .liveUrl("https://example.com").status(ProjectStatus.ACTIVE)
                .developer(developer).build();
        project.setPublicId("proj-pub");

        Feedback feedback = Feedback.builder()
                .title("Bug title")
                .description("A detailed bug description")
                .feedbackType(FeedbackType.BUG)
                .status(FeedbackStatus.IN_PROGRESS)
                .project(project)
                .tester(tester)
                .rejectionReason(null)
                .build();
        feedback.setPublicId("fb-pub");
        feedback.setCreatedAt(created);

        FeedbackResponse response = FeedbackResponse.fromEntity(feedback, 7L, true);

        assertThat(response.publicId()).isEqualTo("fb-pub");
        assertThat(response.title()).isEqualTo("Bug title");
        assertThat(response.description()).isEqualTo("A detailed bug description");
        assertThat(response.feedbackType()).isEqualTo(FeedbackType.BUG);
        assertThat(response.status()).isEqualTo(FeedbackStatus.IN_PROGRESS);
        assertThat(response.projectPublicId()).isEqualTo("proj-pub");
        assertThat(response.projectTitle()).isEqualTo("My Project");
        assertThat(response.tester()).isNotNull();
        assertThat(response.tester().publicId()).isEqualTo("tester-pub");
        assertThat(response.tester().fullName()).isEqualTo("Tester");
        assertThat(response.createdAt()).isEqualTo(created);
        assertThat(response.rejectionReason()).isNull();
        assertThat(response.votesCount()).isEqualTo(7L);
        assertThat(response.votedByCurrentUser()).isTrue();
    }

    @Test
    @DisplayName("fromEntity should preserve rejection reason")
    void fromEntityShouldPreserveRejectionReason() {
        User dev = User.builder().email("d@e.com").password("p").fullName("D").role(Role.USER).points(0).build();
        User tester = User.builder().email("t@e.com").password("p").fullName("T").role(Role.USER).points(0).build();
        Project project = Project.builder()
                .title("P").description("D").liveUrl("https://x.com")
                .status(ProjectStatus.ACTIVE).developer(dev).build();
        Feedback fb = Feedback.builder()
                .title("T").description("D").feedbackType(FeedbackType.GENERAL)
                .status(FeedbackStatus.REJECTED).project(project).tester(tester)
                .rejectionReason("Not reproducible").build();

        FeedbackResponse response = FeedbackResponse.fromEntity(fb, 0L, false);

        assertThat(response.rejectionReason()).isEqualTo("Not reproducible");
        assertThat(response.status()).isEqualTo(FeedbackStatus.REJECTED);
    }
}