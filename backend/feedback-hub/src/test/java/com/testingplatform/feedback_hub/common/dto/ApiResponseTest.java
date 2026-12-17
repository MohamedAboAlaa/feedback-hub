package com.testingplatform.feedback_hub.common.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ApiResponse Unit Tests")
class ApiResponseTest {

    @Nested
    @DisplayName("success(data, message)")
    class SuccessWithData {

        @Test
        @DisplayName("should build success response with data and message")
        void shouldBuildSuccessResponseWithData() {
            // Arrange
            String data = "payload";
            String message = "Operation completed";

            // Act
            ApiResponse<String> response = ApiResponse.success(data, message);

            // Assert
            assertThat(response.isSuccess()).isTrue();
            assertThat(response.getMessage()).isEqualTo(message);
            assertThat(response.getData()).isEqualTo(data);
            assertThat(response.getTimestamp()).isNotNull();
            assertThat(response.getTimestamp()).isBeforeOrEqualTo(LocalDateTime.now());
        }

        @Test
        @DisplayName("should allow null data")
        void shouldAllowNullData() {
            ApiResponse<Object> response = ApiResponse.success(null, "No content");

            assertThat(response.isSuccess()).isTrue();
            assertThat(response.getData()).isNull();
            assertThat(response.getMessage()).isEqualTo("No content");
        }
    }

    @Nested
    @DisplayName("success(message)")
    class SuccessWithoutData {

        @Test
        @DisplayName("should build success response without data")
        void shouldBuildSuccessResponseWithoutData() {
            ApiResponse<Void> response = ApiResponse.success("Deleted");

            assertThat(response.isSuccess()).isTrue();
            assertThat(response.getMessage()).isEqualTo("Deleted");
            assertThat(response.getData()).isNull();
            assertThat(response.getTimestamp()).isNotNull();
        }
    }

    @Nested
    @DisplayName("error(message)")
    class Error {

        @Test
        @DisplayName("should build error response")
        void shouldBuildErrorResponse() {
            ApiResponse<Void> response = ApiResponse.error("Something went wrong");

            assertThat(response.isSuccess()).isFalse();
            assertThat(response.getMessage()).isEqualTo("Something went wrong");
            assertThat(response.getData()).isNull();
            assertThat(response.getTimestamp()).isNotNull();
        }
    }

    @Test
    @DisplayName("builder should create empty response with defaults")
    void builderShouldCreateEmptyResponse() {
        ApiResponse<String> response = ApiResponse.<String>builder().build();

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getMessage()).isNull();
        assertThat(response.getData()).isNull();
        assertThat(response.getTimestamp()).isNull();
    }

    @Test
    @DisplayName("no-args constructor should create empty response")
    void noArgsConstructorShouldCreateEmptyResponse() {
        ApiResponse<String> response = new ApiResponse<>();

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getMessage()).isNull();
        assertThat(response.getData()).isNull();
    }

    @Test
    @DisplayName("all-args constructor should set all fields")
    void allArgsConstructorShouldSetAllFields() {
        LocalDateTime now = LocalDateTime.now();

        ApiResponse<String> response = new ApiResponse<>(true, "ok", "data", now);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("ok");
        assertThat(response.getData()).isEqualTo("data");
        assertThat(response.getTimestamp()).isEqualTo(now);
    }
}