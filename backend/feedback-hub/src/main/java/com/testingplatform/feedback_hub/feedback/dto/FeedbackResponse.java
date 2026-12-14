package com.testingplatform.feedback_hub.feedback.dto;

import com.testingplatform.feedback_hub.feedback.domain.Feedback;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackType;
import com.testingplatform.feedback_hub.user.dto.UserPublicResponse;

import java.time.LocalDateTime;

public record FeedbackResponse (
        String publicId,
        String title,
        String description,
        FeedbackType feedbackType,
        FeedbackStatus status,
        String projectPublicId,
        String projectTitle,
        UserPublicResponse tester,
        LocalDateTime createdAt,
        String rejectionReason,
        long votesCount,
        boolean votedByCurrentUser
) {
    public static FeedbackResponse fromEntity(Feedback feedback, long votesCount, boolean votedByCurrentUser) {
        return new FeedbackResponse(
                feedback.getPublicId(),
                feedback.getTitle(),
                feedback.getDescription(),
                feedback.getFeedbackType(),
                feedback.getStatus(),
                feedback.getProject().getPublicId(),
                feedback.getProject().getTitle(),
                UserPublicResponse.fromEntity(feedback.getTester()),
                feedback.getCreatedAt(),
                feedback.getRejectionReason(),
                votesCount,
                votedByCurrentUser
        );
    }
}