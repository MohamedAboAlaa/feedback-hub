package com.testingplatform.feedback_hub.feedback.dto;

import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateFeedbackStatusRequest (
        @NotNull(message = "Feedback status is required")
        FeedbackStatus feedbackStatus,
        String rejectionReason
) {}
