package com.testingplatform.feedback_hub.feedback.service;

import com.testingplatform.feedback_hub.common.exception.ResourceNotFoundException;
import com.testingplatform.feedback_hub.feedback.domain.Feedback;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackPointAward;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackVote;
import com.testingplatform.feedback_hub.feedback.dto.CreateFeedbackRequest;
import com.testingplatform.feedback_hub.feedback.dto.FeedbackResponse;
import com.testingplatform.feedback_hub.feedback.dto.UpdateFeedbackStatusRequest;
import com.testingplatform.feedback_hub.feedback.dto.VoteResponse;
import com.testingplatform.feedback_hub.feedback.repository.FeedbackPointAwardRepository;
import com.testingplatform.feedback_hub.feedback.repository.FeedbackRepository;
import com.testingplatform.feedback_hub.feedback.repository.FeedbackVoteRepository;
import com.testingplatform.feedback_hub.project.ProjectRepository;
import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class FeedbackService {
    private static final int POINTS_REWARD_PER_RESOLVED_FEEDBACK = 10;

    private final FeedbackRepository feedbackRepository;
    private final ProjectRepository projectRepository;
    private final FeedbackPointAwardRepository feedbackPointAwardRepository;
    private final FeedbackVoteRepository feedbackVoteRepository;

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

        return FeedbackResponse.fromEntity(savedFeedback, 0L, false);
    }

    @Transactional(readOnly = true)
    public FeedbackResponse getFeedbackByPublicId(String publicId, User currentUser) {
        Feedback feedback = findFeedbackByPublicIdOrThrow(publicId);
        return toFeedbackResponse(feedback, currentUser);
    }

    @Transactional(readOnly = true)
    public Page<FeedbackResponse> getFeedbacksByProject(String projectPublicId, Pageable pageable, User currentUser) {
        Page<Feedback> page = feedbackRepository.findByProjectPublicId(projectPublicId, pageable);
        return mapPageToResponse(page, currentUser);
    }

    @Transactional(readOnly = true)
    public Page<FeedbackResponse> getFeedbacksByProjectAndStatus(String projectPublicId, FeedbackStatus status, Pageable pageable, User currentUser) {
        Page<Feedback> page = feedbackRepository.findByProjectPublicIdAndStatus(projectPublicId, status, pageable);
        return mapPageToResponse(page, currentUser);
    }

    @Transactional(readOnly = true)
    public Page<FeedbackResponse> getFeedbacksByTester(String testerPublicId, Pageable pageable, User currentUser) {
        Page<Feedback> page = feedbackRepository.findByTesterPublicId(testerPublicId, pageable);
        return mapPageToResponse(page, currentUser);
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
            return toFeedbackResponse(feedback, currentUser);
        }

        if (oldStatus == FeedbackStatus.OPEN && newStatus != FeedbackStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot transition feedback from OPEN to " + newStatus + "; move it to IN_PROGRESS first");
        }

        if (oldStatus == FeedbackStatus.IN_PROGRESS && newStatus == FeedbackStatus.OPEN) {
            throw new IllegalStateException("Cannot transition feedback from IN_PROGRESS back to OPEN");
        }

        if (newStatus == FeedbackStatus.RESOLVED) {
            User tester = feedback.getTester();
            FeedbackPointAward feedbackPointAward = FeedbackPointAward.builder()
                                                    .pointsAwarded(POINTS_REWARD_PER_RESOLVED_FEEDBACK)
                                                    .feedback(feedback)
                                                    .tester(tester)
                                                    .build();
            feedbackPointAwardRepository.saveAndFlush(feedbackPointAward);
            tester.setPoints(tester.getPoints() + POINTS_REWARD_PER_RESOLVED_FEEDBACK);
        } else if (newStatus == FeedbackStatus.REJECTED) {
            if(request.rejectionReason() == null || request.rejectionReason().isBlank()){
                throw new IllegalArgumentException("Rejection reason is required when rejecting feedback");
            }
            feedback.setRejectionReason(request.rejectionReason().trim());
        }

        feedback.setStatus(newStatus);
        return toFeedbackResponse(feedback, currentUser);
    }

    @Transactional
    public void deleteFeedback(String publicId, User currentUser) {
        Feedback feedback = findFeedbackByPublicIdOrThrow(publicId);

        boolean isFeedbackTester = feedback.getTester().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isFeedbackTester && !isAdmin) {
            throw new AccessDeniedException("You are not authorized to delete this feedback");
        }

        if (feedback.getStatus() == FeedbackStatus.OPEN) {
            feedbackRepository.delete(feedback);
        } else {
            throw new IllegalStateException("Cannot delete feedback when status is " + feedback.getStatus() + "; only OPEN feedback can be deleted");
        }
    }

    @Transactional
    public VoteResponse toggleVote(String feedbackPublicId, User currentUser) {
        Feedback feedback = findFeedbackByPublicIdOrThrow(feedbackPublicId);

        if (feedback.getProject().getDeveloper().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Project owners cannot vote on feedbacks for their own project");
        }

        if (feedback.getStatus() == FeedbackStatus.RESOLVED || feedback.getStatus() == FeedbackStatus.REJECTED) {
            throw new IllegalStateException("Cannot vote on feedback when status is " + feedback.getStatus());
        }

        Optional<FeedbackVote> existingVote =
                feedbackVoteRepository.findByFeedbackIdAndUserId(feedback.getId(), currentUser.getId());

        boolean voted;
        if (existingVote.isPresent()) {
            feedbackVoteRepository.delete(existingVote.get());
            voted = false;
        } else {
            FeedbackVote vote = FeedbackVote.builder()
                    .feedback(feedback)
                    .user(currentUser)
                    .build();
            feedbackVoteRepository.saveAndFlush(vote);
            voted = true;
        }

        long votesCount = feedbackVoteRepository.countByFeedbackId(feedback.getId());
        return new VoteResponse(feedback.getPublicId(), voted, votesCount);
    }

    private Feedback findFeedbackByPublicIdOrThrow(String publicId) {
        return feedbackRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + publicId));
    }

    private Page<FeedbackResponse> mapPageToResponse(Page<Feedback> feedbackPage, User currentUser) {
        List<Feedback> feedbacks = feedbackPage.getContent();
        if (feedbacks.isEmpty()) {
            return Page.empty(feedbackPage.getPageable());
        }

        List<Long> feedbackIds = feedbacks.stream()
                .map(Feedback::getId)
                .toList();

        Map<Long, Long> votesCountMap = new HashMap<>();
        for (Object[] row : feedbackVoteRepository.countVotesByFeedbackIds(feedbackIds)) {
            votesCountMap.put((Long) row[0], (Long) row[1]);
        }

        Set<Long> votedFeedbackIds = (currentUser != null)
                ? feedbackVoteRepository.findVotedFeedbackIdsByUser(feedbackIds, currentUser.getId())
                : Set.of();

        return feedbackPage.map(fb -> FeedbackResponse.fromEntity(
                fb,
                votesCountMap.getOrDefault(fb.getId(), 0L),
                votedFeedbackIds.contains(fb.getId())
        ));
    }

    private FeedbackResponse toFeedbackResponse(Feedback feedback, User currentUser) {
        long votesCount = feedbackVoteRepository.countByFeedbackId(feedback.getId());
        boolean votedByCurrentUser = currentUser != null
                && feedbackVoteRepository.findByFeedbackIdAndUserId(feedback.getId(), currentUser.getId()).isPresent();
        return FeedbackResponse.fromEntity(feedback, votesCount, votedByCurrentUser);
    }
}
