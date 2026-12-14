package com.testingplatform.feedback_hub.feedback;

import com.testingplatform.feedback_hub.feedback.domain.Feedback;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackPointAward;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackType;
import com.testingplatform.feedback_hub.feedback.dto.CreateFeedbackRequest;
import com.testingplatform.feedback_hub.feedback.dto.FeedbackResponse;
import com.testingplatform.feedback_hub.feedback.dto.UpdateFeedbackStatusRequest;
import com.testingplatform.feedback_hub.feedback.repository.FeedbackPointAwardRepository;
import com.testingplatform.feedback_hub.feedback.repository.FeedbackRepository;
import com.testingplatform.feedback_hub.feedback.repository.FeedbackVoteRepository;
import com.testingplatform.feedback_hub.feedback.service.FeedbackService;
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
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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

    @Mock
    private FeedbackPointAwardRepository feedbackPointAwardRepository;

    @Mock
    private FeedbackVoteRepository feedbackVoteRepository;

    @InjectMocks
    private FeedbackService feedbackService;

    @Test
    @DisplayName("Prevent the developer from adding feedback to their own project")
    void createFeedback_ShouldThrowException_WhenDeveloperSubmitsOnOwnProject() {
        User developer = User.builder().id(1L).build();
        Project project = Project.builder().id(10L).developer(developer).build();
        CreateFeedbackRequest request = new CreateFeedbackRequest("Bug Title", "Bug Desc", FeedbackType.BUG);

        when(projectRepository.findByPublicId("proj-123")).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> feedbackService.createFeedback("proj-123", request, developer))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Developers cannot submit feedback on their own projects");
    }

    @Test
    @DisplayName("Add 10 points and save award when status changes from IN_PROGRESS to RESOLVED")
    void updateFeedbackStatus_ShouldGrantPoints_WhenStatusChangesFromInProgressToResolved() {
        User developer = User.builder().id(1L).role(Role.USER).build();
        User tester = User.builder().id(2L).points(0).build();
        Project project = Project.builder().developer(developer).build();
        Feedback feedback = Feedback.builder()
                .publicId("fb-123")
                .status(FeedbackStatus.IN_PROGRESS)
                .project(project)
                .tester(tester)
                .build();

        UpdateFeedbackStatusRequest request = new UpdateFeedbackStatusRequest(FeedbackStatus.RESOLVED, null);

        when(feedbackRepository.findByPublicId("fb-123")).thenReturn(Optional.of(feedback));
        when(feedbackPointAwardRepository.saveAndFlush(any(FeedbackPointAward.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FeedbackResponse response = feedbackService.updateFeedbackStatus("fb-123", request, developer);

        assertThat(response.status()).isEqualTo(FeedbackStatus.RESOLVED);
        assertThat(tester.getPoints()).isEqualTo(10);
        verify(feedbackPointAwardRepository).saveAndFlush(any(FeedbackPointAward.class));
    }

    @Test
    @DisplayName("Do not add points when duplicate award violates unique constraint")
    void updateFeedbackStatus_ShouldNotGrantPoints_WhenAwardAlreadyExists() {
        User developer = User.builder().id(1L).role(Role.USER).build();
        User tester = User.builder().id(2L).points(0).build();
        Project project = Project.builder().developer(developer).build();
        Feedback feedback = Feedback.builder()
                .publicId("fb-123")
                .status(FeedbackStatus.IN_PROGRESS)
                .project(project)
                .tester(tester)
                .build();

        UpdateFeedbackStatusRequest request = new UpdateFeedbackStatusRequest(FeedbackStatus.RESOLVED, null);

        when(feedbackRepository.findByPublicId("fb-123")).thenReturn(Optional.of(feedback));
        when(feedbackPointAwardRepository.saveAndFlush(any(FeedbackPointAward.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate feedback_id"));

        assertThatThrownBy(() -> feedbackService.updateFeedbackStatus("fb-123", request, developer))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThat(tester.getPoints()).isZero();
    }

    @Test
    @DisplayName("Reject transitioning directly from OPEN to RESOLVED without IN_PROGRESS")
    void updateFeedbackStatus_ShouldThrowException_WhenTransitioningFromOpenDirectlyToResolved() {
        User developer = User.builder().id(1L).role(Role.USER).build();
        User tester = User.builder().id(2L).points(0).build();
        Project project = Project.builder().developer(developer).build();
        Feedback feedback = Feedback.builder()
                .publicId("fb-123")
                .status(FeedbackStatus.OPEN)
                .project(project)
                .tester(tester)
                .build();

        UpdateFeedbackStatusRequest request = new UpdateFeedbackStatusRequest(FeedbackStatus.RESOLVED, null);

        when(feedbackRepository.findByPublicId("fb-123")).thenReturn(Optional.of(feedback));

        assertThatThrownBy(() -> feedbackService.updateFeedbackStatus("fb-123", request, developer))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("IN_PROGRESS");

        assertThat(tester.getPoints()).isZero();
        verify(feedbackPointAwardRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Reject reverting from IN_PROGRESS back to OPEN")
    void updateFeedbackStatus_ShouldThrowException_WhenRevertingFromInProgressToOpen() {
        User developer = User.builder().id(1L).role(Role.USER).build();
        User tester = User.builder().id(2L).points(0).build();
        Project project = Project.builder().developer(developer).build();
        Feedback feedback = Feedback.builder()
                .publicId("fb-123")
                .status(FeedbackStatus.IN_PROGRESS)
                .project(project)
                .tester(tester)
                .build();

        UpdateFeedbackStatusRequest request = new UpdateFeedbackStatusRequest(FeedbackStatus.OPEN, null);

        when(feedbackRepository.findByPublicId("fb-123")).thenReturn(Optional.of(feedback));

        assertThatThrownBy(() -> feedbackService.updateFeedbackStatus("fb-123", request, developer))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("IN_PROGRESS");

        verify(feedbackPointAwardRepository, never()).saveAndFlush(any());
    }
}