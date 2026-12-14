package com.testingplatform.feedback_hub.feedback.dto;

public record VoteResponse(
        String feedbackPublicId,
        boolean voted,
        long votesCount
) {
}