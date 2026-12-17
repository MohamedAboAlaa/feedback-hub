package com.testingplatform.feedback_hub.common.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ResourceNotFoundException Unit Tests")
class ResourceNotFoundExceptionTest {

    @Test
    @DisplayName("should have @ResponseStatus(NOT_FOUND)")
    void shouldHaveNotFoundResponseStatus() {
        ResponseStatus annotation = ResourceNotFoundException.class.getAnnotation(ResponseStatus.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.value()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("message constructor should store message")
    void messageConstructorShouldStoreMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("User not found");

        assertThat(ex.getMessage()).isEqualTo("User not found");
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("helper constructor should format message correctly")
    void helperConstructorShouldFormatMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Project", "id", 5L);

        assertThat(ex.getMessage()).isEqualTo("Project not found with id : '5'");
    }

    @Test
    @DisplayName("helper constructor should format message with string value")
    void helperConstructorShouldFormatMessageWithStringValue() {
        ResourceNotFoundException ex = new ResourceNotFoundException("User", "email", "test@example.com");

        assertThat(ex.getMessage()).isEqualTo("User not found with email : 'test@example.com'");
    }

    @Test
    @DisplayName("helper constructor should handle null field value")
    void helperConstructorShouldHandleNullFieldValue() {
        ResourceNotFoundException ex = new ResourceNotFoundException("User", "id", null);

        assertThat(ex.getMessage()).isEqualTo("User not found with id : 'null'");
    }
}