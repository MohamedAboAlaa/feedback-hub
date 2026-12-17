package com.testingplatform.feedback_hub.common.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("DuplicateResourceException Unit Tests")
class DuplicateResourceExceptionTest {

    @Test
    @DisplayName("should store message and extend RuntimeException")
    void shouldStoreMessageAndExtendRuntimeException() {
        DuplicateResourceException ex = new DuplicateResourceException("Duplicate email");

        assertThat(ex.getMessage()).isEqualTo("Duplicate email");
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("should handle null message")
    void shouldHandleNullMessage() {
        DuplicateResourceException ex = new DuplicateResourceException(null);

        assertThat(ex.getMessage()).isNull();
    }
}