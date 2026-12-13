package com.testingplatform.feedback_hub.feedback;

import com.testingplatform.feedback_hub.feedback.domain.Feedback;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackType;
import com.testingplatform.feedback_hub.feedback.dto.CreateFeedbackRequest;
import com.testingplatform.feedback_hub.feedback.dto.FeedbackResponse;
import com.testingplatform.feedback_hub.feedback.dto.UpdateFeedbackStatusRequest;
import com.testingplatform.feedback_hub.project.ProjectRepository;
import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.user.UserRepository;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock
    private FeedbackRepository feedbackRepository;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FeedbackService feedbackService;

    @Test
    @DisplayName("Prevent the developer from adding feedback to their own project")
    void createFeedback_ShouldThrowException_WhenDeveloperSubmitsOnOwnProject() {
        // Arrange
        User developer = User.builder().id(1L).build();
        Project project = Project.builder().id(10L).developer(developer).build();

        CreateFeedbackRequest request = new CreateFeedbackRequest("Bug Title", "Bug Desc", FeedbackType.BUG);

        when(projectRepository.findByPublicId("proj-123")).thenReturn(Optional.of(project));

        // Act & Assert
        assertThatThrownBy(() -> feedbackService.createFeedback("proj-123", request, developer))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Developers cannot submit feedback on their own projects");
    }

    @Test
    @DisplayName("Add 10 points to the tester when the feedback status is changed to RESOLVED")
    void updateFeedbackStatus_ShouldGrantPoints_WhenStatusChangesToResolved() {
        // Arrange
        User developer = User.builder().id(1L).role(Role.USER).build();
        User tester = User.builder().id(2L).points(0).build();

        Project project = Project.builder().developer(developer).build();

        Feedback feedback = Feedback.builder()
                .publicId("fb-123")
                .status(FeedbackStatus.OPEN)
                .project(project)
                .tester(tester)
                .build();

        UpdateFeedbackStatusRequest request = new UpdateFeedbackStatusRequest(FeedbackStatus.RESOLVED, "Your feedback is not right");

        when(feedbackRepository.findByPublicId("fb-123")).thenReturn(Optional.of(feedback));

        // Act
        FeedbackResponse response = feedbackService.updateFeedbackStatus("fb-123", request, developer);

        // Assert
        assertThat(response.status()).isEqualTo(FeedbackStatus.RESOLVED);
        assertThat(tester.getPoints()).isEqualTo(10);
        verify(userRepository).save(tester);
    }
}