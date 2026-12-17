package com.testingplatform.feedback_hub.feedback;

import com.testingplatform.feedback_hub.common.exception.ResourceNotFoundException;
import com.testingplatform.feedback_hub.feedback.domain.*;
import com.testingplatform.feedback_hub.feedback.dto.*;
import com.testingplatform.feedback_hub.feedback.repository.FeedbackPointAwardRepository;
import com.testingplatform.feedback_hub.feedback.repository.FeedbackRepository;
import com.testingplatform.feedback_hub.feedback.repository.FeedbackVoteRepository;
import com.testingplatform.feedback_hub.feedback.service.FeedbackService;
import com.testingplatform.feedback_hub.project.ProjectRepository;
import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FeedbackService Unit Tests")
class FeedbackServiceTest {

    @Mock private FeedbackRepository feedbackRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private FeedbackPointAwardRepository feedbackPointAwardRepository;
    @Mock private FeedbackVoteRepository feedbackVoteRepository;

    @InjectMocks
    private FeedbackService feedbackService;

    private User developer, tester, otherUser, admin;
    private Project project;
    private Feedback feedback;

    @BeforeEach
    void setUp() {
        developer = user(1L, "dev-pub", "dev@example.com", Role.USER, 0);
        tester = user(2L, "tester-pub", "tester@example.com", Role.USER, 0);
        otherUser = user(3L, "other-pub", "other@example.com", Role.USER, 0);
        admin = user(4L, "admin-pub", "admin@example.com", Role.ADMIN, 0);

        project = Project.builder()
                .title("My Project").description("A detailed description of the project")
                .liveUrl("https://example.com").status(ProjectStatus.ACTIVE)
                .developer(developer).build();
        project.setId(10L);
        project.setPublicId("proj-pub");

        feedback = Feedback.builder()
                .title("Bug title").description("A detailed bug description")
                .feedbackType(FeedbackType.BUG).status(FeedbackStatus.OPEN)
                .project(project).tester(tester).build();
        feedback.setId(20L);
        feedback.setPublicId("fb-pub");
        feedback.setCreatedAt(LocalDateTime.of(2024, 1, 15, 10, 30));
    }

    private User user(Long id, String pubId, String email, Role role, int points) {
        User u = User.builder().email(email).password("p").fullName("User").role(role).points(points).build();
        u.setId(id);
        u.setPublicId(pubId);
        return u;
    }

    // ==================== createFeedback ====================

    @Nested
    @DisplayName("createFeedback")
    class CreateFeedback {

        @Test
        @DisplayName("should create feedback with OPEN status")
        void shouldCreateFeedback() {
            CreateFeedbackRequest req = new CreateFeedbackRequest(
                    "New Bug", "A detailed description here", FeedbackType.BUG);
            when(projectRepository.findByPublicId("proj-pub")).thenReturn(Optional.of(project));
            when(feedbackRepository.save(any(Feedback.class))).thenAnswer(inv -> {
                Feedback f = inv.getArgument(0);
                f.setId(21L);
                f.setPublicId("new-fb-pub");
                return f;
            });

            FeedbackResponse response = feedbackService.createFeedback("proj-pub", req, tester);

            ArgumentCaptor<Feedback> captor = ArgumentCaptor.forClass(Feedback.class);
            verify(feedbackRepository).save(captor.capture());
            Feedback saved = captor.getValue();
            assertThat(saved.getTitle()).isEqualTo("New Bug");
            assertThat(saved.getStatus()).isEqualTo(FeedbackStatus.OPEN);
            assertThat(saved.getProject()).isSameAs(project);
            assertThat(saved.getTester()).isSameAs(tester);

            assertThat(response.publicId()).isEqualTo("new-fb-pub");
            assertThat(response.votesCount()).isZero();
            assertThat(response.votedByCurrentUser()).isFalse();
        }

        @Test
        @DisplayName("should reject when developer submits feedback on own project")
        void shouldRejectWhenDeveloperOnOwnProject() {
            CreateFeedbackRequest req = new CreateFeedbackRequest(
                    "New Bug", "A detailed description here", FeedbackType.BUG);
            when(projectRepository.findByPublicId("proj-pub")).thenReturn(Optional.of(project));

            assertThatThrownBy(() -> feedbackService.createFeedback("proj-pub", req, developer))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Developers cannot submit feedback on their own projects");

            verify(feedbackRepository, never()).save(any());
        }

        @Test
        @DisplayName("should throw when project not found")
        void shouldThrowWhenProjectNotFound() {
            CreateFeedbackRequest req = new CreateFeedbackRequest(
                    "New Bug", "A detailed description here", FeedbackType.BUG);
            when(projectRepository.findByPublicId("missing")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> feedbackService.createFeedback("missing", req, tester))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Project not found with id: missing");
        }
    }

    // ==================== getFeedbackByPublicId ====================

    @Nested
    @DisplayName("getFeedbackByPublicId")
    class GetFeedbackByPublicId {

        @Test
        @DisplayName("should return feedback with vote info")
        void shouldReturnFeedback() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));
            when(feedbackVoteRepository.countByFeedbackId(20L)).thenReturn(3L);
            when(feedbackVoteRepository.findByFeedbackIdAndUserId(20L, 2L))
                    .thenReturn(Optional.of(new FeedbackVote()));

            FeedbackResponse response = feedbackService.getFeedbackByPublicId("fb-pub", tester);

            assertThat(response.publicId()).isEqualTo("fb-pub");
            assertThat(response.votesCount()).isEqualTo(3L);
            assertThat(response.votedByCurrentUser()).isTrue();
        }

        @Test
        @DisplayName("should return votedByCurrentUser=false when user has not voted")
        void shouldReturnFalseWhenNotVoted() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));
            when(feedbackVoteRepository.countByFeedbackId(20L)).thenReturn(3L);
            when(feedbackVoteRepository.findByFeedbackIdAndUserId(20L, 3L))
                    .thenReturn(Optional.empty());

            FeedbackResponse response = feedbackService.getFeedbackByPublicId("fb-pub", otherUser);

            assertThat(response.votedByCurrentUser()).isFalse();
        }

        @Test
        @DisplayName("should throw when not found")
        void shouldThrowWhenNotFound() {
            when(feedbackRepository.findByPublicId("missing")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> feedbackService.getFeedbackByPublicId("missing", tester))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // ==================== getFeedbacksByProject ====================

    @Nested
    @DisplayName("getFeedbacksByProject")
    class GetFeedbacksByProject {

        @Test
        @DisplayName("should return mapped page with batch vote counts")
        void shouldReturnMappedPage() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Feedback> page = new PageImpl<>(List.of(feedback), pageable, 1);

            when(feedbackRepository.findByProjectPublicId("proj-pub", pageable)).thenReturn(page);
            when(feedbackVoteRepository.countVotesByFeedbackIds(List.of(20L)))
                    .thenReturn(List.<Object[]>of(new Object[]{20L, 5L}));
            when(feedbackVoteRepository.findVotedFeedbackIdsByUser(List.of(20L), 2L))
                    .thenReturn(Set.of(20L));

            Page<FeedbackResponse> result = feedbackService.getFeedbacksByProject("proj-pub", pageable, tester);

            assertThat(result.getTotalElements()).isEqualTo(1);
            FeedbackResponse r = result.getContent().get(0);
            assertThat(r.publicId()).isEqualTo("fb-pub");
            assertThat(r.votesCount()).isEqualTo(5L);
            assertThat(r.votedByCurrentUser()).isTrue();
        }

        @Test
        @DisplayName("should return empty page when no feedbacks")
        void shouldReturnEmptyPage() {
            Pageable pageable = PageRequest.of(0, 10);
            when(feedbackRepository.findByProjectPublicId("proj-pub", pageable))
                    .thenReturn(Page.empty(pageable));

            Page<FeedbackResponse> result = feedbackService.getFeedbacksByProject("proj-pub", pageable, tester);

            assertThat(result.getTotalElements()).isZero();
            verify(feedbackVoteRepository, never()).countVotesByFeedbackIds(anyList());
        }
    }

    // ==================== getFeedbacksByProjectAndStatus ====================

    @Nested
    @DisplayName("getFeedbacksByProjectAndStatus")
    class GetFeedbacksByProjectAndStatus {

        @Test
        @DisplayName("should filter by status and map page")
        void shouldFilterByStatus() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Feedback> page = new PageImpl<>(List.of(feedback), pageable, 1);

            when(feedbackRepository.findByProjectPublicIdAndStatus("proj-pub", FeedbackStatus.OPEN, pageable))
                    .thenReturn(page);
            when(feedbackVoteRepository.countVotesByFeedbackIds(List.of(20L)))
                    .thenReturn(List.<Object[]>of());
            when(feedbackVoteRepository.findVotedFeedbackIdsByUser(List.of(20L), 2L))
                    .thenReturn(Set.of());

            Page<FeedbackResponse> result = feedbackService.getFeedbacksByProjectAndStatus(
                    "proj-pub", FeedbackStatus.OPEN, pageable, tester);

            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    // ==================== getFeedbacksByTester ====================

    @Nested
    @DisplayName("getFeedbacksByTester")
    class GetFeedbacksByTester {

        @Test
        @DisplayName("should return mapped page for tester")
        void shouldReturnTesterFeedbacks() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Feedback> page = new PageImpl<>(List.of(feedback), pageable, 1);

            when(feedbackRepository.findByTesterPublicId("tester-pub", pageable)).thenReturn(page);
            when(feedbackVoteRepository.countVotesByFeedbackIds(List.of(20L)))
                    .thenReturn(List.<Object[]>of());
            when(feedbackVoteRepository.findVotedFeedbackIdsByUser(List.of(20L), 2L))
                    .thenReturn(Set.of());

            Page<FeedbackResponse> result = feedbackService.getFeedbacksByTester("tester-pub", pageable, tester);

            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    // ==================== updateFeedbackStatus ====================

    @Nested
    @DisplayName("updateFeedbackStatus")
    class UpdateFeedbackStatus {

        @Test
        @DisplayName("should allow OPEN -> IN_PROGRESS by developer")
        void shouldAllowOpenToInProgress() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));
            when(feedbackVoteRepository.countByFeedbackId(20L)).thenReturn(0L);
            when(feedbackVoteRepository.findByFeedbackIdAndUserId(20L, 1L)).thenReturn(Optional.empty());

            UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(FeedbackStatus.IN_PROGRESS, null);
            FeedbackResponse response = feedbackService.updateFeedbackStatus("fb-pub", req, developer);

            assertThat(feedback.getStatus()).isEqualTo(FeedbackStatus.IN_PROGRESS);
            assertThat(response.status()).isEqualTo(FeedbackStatus.IN_PROGRESS);
        }

        @Test
        @DisplayName("should allow admin to update status")
        void shouldAllowAdmin() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));
            when(feedbackVoteRepository.countByFeedbackId(20L)).thenReturn(0L);
            when(feedbackVoteRepository.findByFeedbackIdAndUserId(20L, 4L)).thenReturn(Optional.empty());

            UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(FeedbackStatus.IN_PROGRESS, null);
            FeedbackResponse response = feedbackService.updateFeedbackStatus("fb-pub", req, admin);

            assertThat(response.status()).isEqualTo(FeedbackStatus.IN_PROGRESS);
        }

        @Test
        @DisplayName("should throw AccessDeniedException when non-owner non-admin")
        void shouldThrowWhenNotAuthorized() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(FeedbackStatus.IN_PROGRESS, null);

            assertThatThrownBy(() -> feedbackService.updateFeedbackStatus("fb-pub", req, otherUser))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("Only the project developer or an admin can update feedback status");
        }

        @Test
        @DisplayName("should throw when oldStatus == RESOLVED")
        void shouldThrowWhenAlreadyResolved() {
            feedback.setStatus(FeedbackStatus.RESOLVED);
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(FeedbackStatus.REJECTED, "x");
            assertThatThrownBy(() -> feedbackService.updateFeedbackStatus("fb-pub", req, developer))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Cannot change status once feedback is already RESOLVED");
        }

        @Test
        @DisplayName("should throw when oldStatus == REJECTED")
        void shouldThrowWhenAlreadyRejected() {
            feedback.setStatus(FeedbackStatus.REJECTED);
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(FeedbackStatus.IN_PROGRESS, null);
            assertThatThrownBy(() -> feedbackService.updateFeedbackStatus("fb-pub", req, developer))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Cannot change status once feedback is already REJECTED");
        }

        @Test
        @DisplayName("should return current response when status unchanged")
        void shouldReturnWhenSameStatus() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));
            when(feedbackVoteRepository.countByFeedbackId(20L)).thenReturn(2L);
            when(feedbackVoteRepository.findByFeedbackIdAndUserId(20L, 1L)).thenReturn(Optional.empty());

            UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(FeedbackStatus.OPEN, null);
            FeedbackResponse response = feedbackService.updateFeedbackStatus("fb-pub", req, developer);

            assertThat(response.status()).isEqualTo(FeedbackStatus.OPEN);
            verify(feedbackPointAwardRepository, never()).saveAndFlush(any());
        }

        @Test
        @DisplayName("should throw when OPEN -> RESOLVED directly")
        void shouldThrowOpenToResolved() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(FeedbackStatus.RESOLVED, null);
            assertThatThrownBy(() -> feedbackService.updateFeedbackStatus("fb-pub", req, developer))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("OPEN to RESOLVED");
        }

        @Test
        @DisplayName("should throw when IN_PROGRESS -> OPEN")
        void shouldThrowInProgressToOpen() {
            feedback.setStatus(FeedbackStatus.IN_PROGRESS);
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(FeedbackStatus.OPEN, null);
            assertThatThrownBy(() -> feedbackService.updateFeedbackStatus("fb-pub", req, developer))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Cannot transition feedback from IN_PROGRESS back to OPEN");
        }

        @Test
        @DisplayName("should award points when IN_PROGRESS -> RESOLVED")
        void shouldAwardPointsOnResolved() {
            feedback.setStatus(FeedbackStatus.IN_PROGRESS);
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));
            when(feedbackVoteRepository.countByFeedbackId(20L)).thenReturn(0L);
            when(feedbackVoteRepository.findByFeedbackIdAndUserId(20L, 1L)).thenReturn(Optional.empty());

            UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(FeedbackStatus.RESOLVED, null);
            FeedbackResponse response = feedbackService.updateFeedbackStatus("fb-pub", req, developer);

            assertThat(feedback.getStatus()).isEqualTo(FeedbackStatus.RESOLVED);
            assertThat(tester.getPoints()).isEqualTo(10); // initial 0 + 10

            ArgumentCaptor<FeedbackPointAward> captor = ArgumentCaptor.forClass(FeedbackPointAward.class);
            verify(feedbackPointAwardRepository).saveAndFlush(captor.capture());
            FeedbackPointAward award = captor.getValue();
            assertThat(award.getPointsAwarded()).isEqualTo(10);
            assertThat(award.getFeedback()).isSameAs(feedback);
            assertThat(award.getTester()).isSameAs(tester);
        }

        @Test
        @DisplayName("should require rejection reason when rejecting")
        void shouldRequireReasonOnReject() {
            feedback.setStatus(FeedbackStatus.IN_PROGRESS);
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(FeedbackStatus.REJECTED, "  ");
            assertThatThrownBy(() -> feedbackService.updateFeedbackStatus("fb-pub", req, developer))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Rejection reason is required when rejecting feedback");
        }

        @Test
        @DisplayName("should trim and save rejection reason")
        void shouldSaveTrimmedRejectionReason() {
            feedback.setStatus(FeedbackStatus.IN_PROGRESS);
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));
            when(feedbackVoteRepository.countByFeedbackId(20L)).thenReturn(0L);
            when(feedbackVoteRepository.findByFeedbackIdAndUserId(20L, 1L)).thenReturn(Optional.empty());

            UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(
                    FeedbackStatus.REJECTED, "  Not reproducible  ");
            FeedbackResponse response = feedbackService.updateFeedbackStatus("fb-pub", req, developer);

            assertThat(feedback.getStatus()).isEqualTo(FeedbackStatus.REJECTED);
            assertThat(feedback.getRejectionReason()).isEqualTo("Not reproducible");
            assertThat(response.rejectionReason()).isEqualTo("Not reproducible");
        }
    }

    // ==================== deleteFeedback ====================

    @Nested
    @DisplayName("deleteFeedback")
    class DeleteFeedback {

        @Test
        @DisplayName("should allow tester to delete own OPEN feedback")
        void shouldAllowTesterToDelete() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            feedbackService.deleteFeedback("fb-pub", tester);

            verify(feedbackRepository).delete(feedback);
        }

        @Test
        @DisplayName("should allow admin to delete OPEN feedback")
        void shouldAllowAdminToDelete() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            feedbackService.deleteFeedback("fb-pub", admin);

            verify(feedbackRepository).delete(feedback);
        }

        @Test
        @DisplayName("should throw AccessDeniedException for non-owner non-admin")
        void shouldThrowForNonOwner() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            assertThatThrownBy(() -> feedbackService.deleteFeedback("fb-pub", otherUser))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("You are not authorized to delete this feedback");
        }

        @Test
        @DisplayName("should throw when feedback is not OPEN")
        void shouldThrowWhenNotOpen() {
            feedback.setStatus(FeedbackStatus.IN_PROGRESS);
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            assertThatThrownBy(() -> feedbackService.deleteFeedback("fb-pub", tester))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("IN_PROGRESS");

            verify(feedbackRepository, never()).delete(any());
        }
    }

    // ==================== toggleVote ====================

    @Nested
    @DisplayName("toggleVote")
    class ToggleVote {

        @Test
        @DisplayName("should add vote when user has not voted")
        void shouldAddVote() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));
            when(feedbackVoteRepository.findByFeedbackIdAndUserId(20L, 3L))
                    .thenReturn(Optional.empty());
            when(feedbackVoteRepository.countByFeedbackId(20L)).thenReturn(1L);

            VoteResponse response = feedbackService.toggleVote("fb-pub", otherUser);

            assertThat(response.voted()).isTrue();
            assertThat(response.votesCount()).isEqualTo(1L);
            assertThat(response.feedbackPublicId()).isEqualTo("fb-pub");
            verify(feedbackVoteRepository).saveAndFlush(any(FeedbackVote.class));
        }

        @Test
        @DisplayName("should remove vote when user has voted")
        void shouldRemoveVote() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));
            FeedbackVote existing = new FeedbackVote();
            when(feedbackVoteRepository.findByFeedbackIdAndUserId(20L, 3L))
                    .thenReturn(Optional.of(existing));
            when(feedbackVoteRepository.countByFeedbackId(20L)).thenReturn(0L);

            VoteResponse response = feedbackService.toggleVote("fb-pub", otherUser);

            assertThat(response.voted()).isFalse();
            assertThat(response.votesCount()).isZero();
            verify(feedbackVoteRepository).delete(existing);
            verify(feedbackVoteRepository, never()).saveAndFlush(any());
        }

        @Test
        @DisplayName("should reject when project developer votes")
        void shouldRejectDeveloper() {
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            assertThatThrownBy(() -> feedbackService.toggleVote("fb-pub", developer))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("Project owners cannot vote on feedbacks for their own project");
        }

        @Test
        @DisplayName("should reject voting on RESOLVED feedback")
        void shouldRejectResolved() {
            feedback.setStatus(FeedbackStatus.RESOLVED);
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            assertThatThrownBy(() -> feedbackService.toggleVote("fb-pub", otherUser))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("RESOLVED");
        }

        @Test
        @DisplayName("should reject voting on REJECTED feedback")
        void shouldRejectRejected() {
            feedback.setStatus(FeedbackStatus.REJECTED);
            when(feedbackRepository.findByPublicId("fb-pub")).thenReturn(Optional.of(feedback));

            assertThatThrownBy(() -> feedbackService.toggleVote("fb-pub", otherUser))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("REJECTED");
        }
    }
}