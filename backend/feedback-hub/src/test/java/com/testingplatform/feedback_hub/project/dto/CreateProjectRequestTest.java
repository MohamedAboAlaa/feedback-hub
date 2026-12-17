package com.testingplatform.feedback_hub.project.dto;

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

@DisplayName("CreateProjectRequest Validation Tests")
class CreateProjectRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        if (factory != null) factory.close();
    }

    @Test
    @DisplayName("should pass validation with valid data")
    void shouldPassWithValidData() {
        CreateProjectRequest req = new CreateProjectRequest(
                "My Project",
                "A detailed description here",
                "https://example.com"
        );

        Set<ConstraintViolation<CreateProjectRequest>> violations = validator.validate(req);

        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should fail when title is blank")
    void shouldFailWhenTitleBlank() {
        CreateProjectRequest req = new CreateProjectRequest(
                "", "A detailed description here", "https://example.com");

        Set<ConstraintViolation<CreateProjectRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("title");
    }

    @Test
    @DisplayName("should fail when title is too short")
    void shouldFailWhenTitleTooShort() {
        CreateProjectRequest req = new CreateProjectRequest(
                "ab", "A detailed description here", "https://example.com");

        Set<ConstraintViolation<CreateProjectRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("title");
    }

    @Test
    @DisplayName("should fail when title is too long")
    void shouldFailWhenTitleTooLong() {
        CreateProjectRequest req = new CreateProjectRequest(
                "a".repeat(101), "A detailed description here", "https://example.com");

        Set<ConstraintViolation<CreateProjectRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("title");
    }

    @Test
    @DisplayName("should fail when description is too short")
    void shouldFailWhenDescriptionTooShort() {
        CreateProjectRequest req = new CreateProjectRequest(
                "My Project", "short", "https://example.com");

        Set<ConstraintViolation<CreateProjectRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("description");
    }

    @Test
    @DisplayName("should fail when liveUrl is blank")
    void shouldFailWhenLiveUrlBlank() {
        CreateProjectRequest req = new CreateProjectRequest(
                "My Project", "A detailed description here", "");

        Set<ConstraintViolation<CreateProjectRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("liveUrl");
    }

    @Test
    @DisplayName("should fail when liveUrl is invalid")
    void shouldFailWhenLiveUrlInvalid() {
        CreateProjectRequest req = new CreateProjectRequest(
                "My Project", "A detailed description here", "not-a-url");

        Set<ConstraintViolation<CreateProjectRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("liveUrl");
    }

    @Test
    @DisplayName("should collect all violations at once")
    void shouldCollectAllViolations() {
        CreateProjectRequest req = new CreateProjectRequest("", "short", "bad");

        Set<ConstraintViolation<CreateProjectRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("title", "description", "liveUrl");
    }
}