package com.testingplatform.feedback_hub.feedback.dto;

import com.testingplatform.feedback_hub.feedback.domain.FeedbackType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateFeedbackRequest (
        @NotBlank(message = "Title is required")
        @Size(min = 3, max = 150, message = "title must be between 3 and 150 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(min = 10, message = "description must be at least 10 characters")
        String description,

        @NotNull(message = "Feedback type is required")
        FeedbackType feedbackType
) {}
