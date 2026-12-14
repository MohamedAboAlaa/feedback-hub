package com.testingplatform.feedback_hub.feedback.dto;

import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateFeedbackStatusRequest (
        @NotNull(message = "Feedback status is required")
        FeedbackStatus feedbackStatus,
        @Size(max = 500, message = "Rejection reason cannot exceed 500 characters")
        String rejectionReason
) {}
