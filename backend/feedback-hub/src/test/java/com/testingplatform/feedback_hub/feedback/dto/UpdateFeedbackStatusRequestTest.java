package com.testingplatform.feedback_hub.feedback.dto;

import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("UpdateFeedbackStatusRequest Validation Tests")
class UpdateFeedbackStatusRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void close() {
        if (factory != null) factory.close();
    }

    @Test
    @DisplayName("should pass with valid status and no rejection reason")
    void shouldPassWithValidStatus() {
        UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(
                FeedbackStatus.IN_PROGRESS, null);

        Set<ConstraintViolation<UpdateFeedbackStatusRequest>> violations = validator.validate(req);

        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should pass with rejection reason within limit")
    void shouldPassWithRejectionReason() {
        UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(
                FeedbackStatus.REJECTED, "Not reproducible");

        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    @DisplayName("should fail when status is null")
    void shouldFailWhenStatusNull() {
        UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(null, null);

        assertThat(validator.validate(req))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("feedbackStatus");
    }

    @Test
    @DisplayName("should fail when rejection reason exceeds 500 chars")
    void shouldFailWhenRejectionReasonTooLong() {
        UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(
                FeedbackStatus.REJECTED, "a".repeat(501));

        assertThat(validator.validate(req))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("rejectionReason");
    }
}