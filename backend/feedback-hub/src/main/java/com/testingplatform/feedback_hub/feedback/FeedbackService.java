package com.testingplatform.feedback_hub.feedback;

import com.testingplatform.feedback_hub.common.exception.ResourceNotFoundException;
import com.testingplatform.feedback_hub.feedback.domain.Feedback;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import com.testingplatform.feedback_hub.feedback.dto.CreateFeedbackRequest;
import com.testingplatform.feedback_hub.feedback.dto.FeedbackResponse;
import com.testingplatform.feedback_hub.feedback.dto.UpdateFeedbackStatusRequest;
import com.testingplatform.feedback_hub.project.ProjectRepository;
import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.user.UserRepository;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FeedbackService {
    private static final int POINTS_REWARD_PER_RESOLVED_FEEDBACK = 10;

    private final FeedbackRepository feedbackRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional
    public FeedbackResponse createFeedback(String projectPublicId, CreateFeedbackRequest request, User currentTester) {
        Project project = projectRepository.findByPublicId(projectPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectPublicId));

        if (project.getDeveloper().getId().equals(currentTester.getId())) {
            throw new IllegalArgumentException("Developers cannot submit feedback on their own projects");
        }

        Feedback feedback = Feedback.builder()
                .title(request.title())
                .description(request.description())
                .feedbackType(request.feedbackType())
                .status(FeedbackStatus.OPEN)
                .project(project)
                .tester(currentTester)
                .build();

        Feedback savedFeedback = feedbackRepository.save(feedback);

        return FeedbackResponse.fromEntity(savedFeedback);
    }

    @Transactional(readOnly = true)
    public FeedbackResponse getFeedbackByPublicId(String publicId) {
        Feedback feedback = findFeedbackByPublicIdOrThrow(publicId);
        return FeedbackResponse.fromEntity(feedback);
    }

    @Transactional(readOnly = true)
    public Page<FeedbackResponse> getFeedbacksByProject(String projectPublicId, Pageable pageable) {
        return feedbackRepository.findByProjectPublicId(projectPublicId, pageable)
                .map(FeedbackResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<FeedbackResponse> getFeedbacksByProjectAndStatus(String projectPublicId, FeedbackStatus status, Pageable pageable) {
        return feedbackRepository.findByProjectPublicIdAndStatus(projectPublicId, status, pageable)
                .map(FeedbackResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<FeedbackResponse> getFeedbacksByTester(String testerPublicId, Pageable pageable) {
        return feedbackRepository.findByTesterPublicId(testerPublicId, pageable)
                .map(FeedbackResponse::fromEntity);
    }

    @Transactional
    public FeedbackResponse updateFeedbackStatus(String publicId, UpdateFeedbackStatusRequest request, User currentUser) {
        Feedback feedback = findFeedbackByPublicIdOrThrow(publicId);

        boolean isProjectDeveloper = feedback.getProject().getDeveloper().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isProjectDeveloper && !isAdmin) {
            throw new AccessDeniedException("Only the project developer or an admin can update feedback status");
        }

        FeedbackStatus oldStatus = feedback.getStatus();
        FeedbackStatus newStatus = request.feedbackStatus();

        if (oldStatus == FeedbackStatus.RESOLVED) {
            throw new IllegalStateException("Cannot change status once feedback is already RESOLVED");
        }

        if (oldStatus == FeedbackStatus.REJECTED) {
            throw new IllegalStateException("Cannot change status once feedback is already REJECTED");
        }

        if (oldStatus == newStatus) {
            return FeedbackResponse.fromEntity(feedback);
        }

        if (newStatus == FeedbackStatus.RESOLVED) {
            User tester = feedback.getTester();
            tester.setPoints(tester.getPoints() + POINTS_REWARD_PER_RESOLVED_FEEDBACK);
            userRepository.save(tester);
        } else if (newStatus == FeedbackStatus.REJECTED) {
            if(request.rejectionReason() == null || request.rejectionReason().isBlank()){
                throw new IllegalArgumentException("Rejection reason is required when rejecting feedback");
            }
            feedback.setRejectionReason(request.rejectionReason().trim());
        }

        feedback.setStatus(newStatus);
        return FeedbackResponse.fromEntity(feedback);
    }

    @Transactional
    public void deleteFeedback(String publicId, User currentUser) {
        Feedback feedback = findFeedbackByPublicIdOrThrow(publicId);

        boolean isFeedbackTester = feedback.getTester().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isFeedbackTester && !isAdmin) {
            throw new AccessDeniedException("You are not authorized to delete this feedback");
        }

        feedbackRepository.delete(feedback);
    }

    // --- Helper Methods ---

    private Feedback findFeedbackByPublicIdOrThrow(String publicId) {
        return feedbackRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + publicId));
    }
}
