package com.testingplatform.feedback_hub.user.dto;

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

@DisplayName("UserRegisterRequest Validation Tests")
class UserRegisterRequestTest {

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
        UserRegisterRequest req = new UserRegisterRequest(
                "test@example.com", "password123", "Test User");

        Set<ConstraintViolation<UserRegisterRequest>> violations = validator.validate(req);

        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should fail when email is blank")
    void shouldFailWhenEmailBlank() {
        UserRegisterRequest req = new UserRegisterRequest("", "password123", "Test User");

        Set<ConstraintViolation<UserRegisterRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("email");
    }

    @Test
    @DisplayName("should fail when email is invalid format")
    void shouldFailWhenEmailInvalid() {
        UserRegisterRequest req = new UserRegisterRequest("not-an-email", "password123", "Test User");

        Set<ConstraintViolation<UserRegisterRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("email");
    }

    @Test
    @DisplayName("should fail when email exceeds 255 characters")
    void shouldFailWhenEmailTooLong() {
        String longEmail = "a".repeat(250) + "@example.com"; // > 255
        UserRegisterRequest req = new UserRegisterRequest(longEmail, "password123", "Test User");

        Set<ConstraintViolation<UserRegisterRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("email");
    }

    @Test
    @DisplayName("should fail when password is too short")
    void shouldFailWhenPasswordTooShort() {
        UserRegisterRequest req = new UserRegisterRequest("test@example.com", "123", "Test User");

        Set<ConstraintViolation<UserRegisterRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("password");
    }

    @Test
    @DisplayName("should fail when password is too long")
    void shouldFailWhenPasswordTooLong() {
        String longPassword = "a".repeat(101);
        UserRegisterRequest req = new UserRegisterRequest("test@example.com", longPassword, "Test User");

        Set<ConstraintViolation<UserRegisterRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("password");
    }

    @Test
    @DisplayName("should fail when fullName is too short")
    void shouldFailWhenFullNameTooShort() {
        UserRegisterRequest req = new UserRegisterRequest("test@example.com", "password123", "A");

        Set<ConstraintViolation<UserRegisterRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("fullName");
    }

    @Test
    @DisplayName("should fail when fullName is too long")
    void shouldFailWhenFullNameTooLong() {
        String longName = "a".repeat(101);
        UserRegisterRequest req = new UserRegisterRequest("test@example.com", "password123", longName);

        Set<ConstraintViolation<UserRegisterRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("fullName");
    }

    @Test
    @DisplayName("should collect all violations at once")
    void shouldCollectAllViolations() {
        UserRegisterRequest req = new UserRegisterRequest("", "1", "A");

        Set<ConstraintViolation<UserRegisterRequest>> violations = validator.validate(req);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("email", "password", "fullName");
    }
}