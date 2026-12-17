package com.testingplatform.feedback_hub.feedback.dto;

import com.testingplatform.feedback_hub.feedback.domain.FeedbackType;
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

@DisplayName("CreateFeedbackRequest Validation Tests")
class CreateFeedbackRequestTest {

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
    @DisplayName("should pass with valid data")
    void shouldPassWithValidData() {
        CreateFeedbackRequest req = new CreateFeedbackRequest(
                "Bug in login", "The login button does nothing when clicked", FeedbackType.BUG);

        Set<ConstraintViolation<CreateFeedbackRequest>> violations = validator.validate(req);

        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should fail when title is blank")
    void shouldFailWhenTitleBlank() {
        CreateFeedbackRequest req = new CreateFeedbackRequest(
                "", "A detailed description here", FeedbackType.BUG);

        assertThat(validator.validate(req))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("title");
    }

    @Test
    @DisplayName("should fail when title is too short")
    void shouldFailWhenTitleTooShort() {
        CreateFeedbackRequest req = new CreateFeedbackRequest(
                "ab", "A detailed description here", FeedbackType.BUG);

        assertThat(validator.validate(req))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("title");
    }

    @Test
    @DisplayName("should fail when title is too long")
    void shouldFailWhenTitleTooLong() {
        CreateFeedbackRequest req = new CreateFeedbackRequest(
                "a".repeat(151), "A detailed description here", FeedbackType.BUG);

        assertThat(validator.validate(req))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("title");
    }

    @Test
    @DisplayName("should fail when description is too short")
    void shouldFailWhenDescriptionTooShort() {
        CreateFeedbackRequest req = new CreateFeedbackRequest(
                "Valid Title", "short", FeedbackType.BUG);

        assertThat(validator.validate(req))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("description");
    }

    @Test
    @DisplayName("should fail when feedbackType is null")
    void shouldFailWhenTypeNull() {
        CreateFeedbackRequest req = new CreateFeedbackRequest(
                "Valid Title", "A detailed description here", null);

        assertThat(validator.validate(req))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("feedbackType");
    }

    @Test
    @DisplayName("should collect all violations at once")
    void shouldCollectAllViolations() {
        CreateFeedbackRequest req = new CreateFeedbackRequest("", "short", null);

        assertThat(validator.validate(req))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("title", "description", "feedbackType");
    }
}