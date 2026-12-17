package com.testingplatform.feedback_hub.feedback.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("VoteResponse DTO Unit Tests")
class VoteResponseTest {

    @Test
    @DisplayName("should store voted=true and count")
    void shouldStoreVotedTrue() {
        VoteResponse response = new VoteResponse("fb-123", true, 5L);

        assertThat(response.feedbackPublicId()).isEqualTo("fb-123");
        assertThat(response.voted()).isTrue();
        assertThat(response.votesCount()).isEqualTo(5L);
    }

    @Test
    @DisplayName("should store voted=false and count")
    void shouldStoreVotedFalse() {
        VoteResponse response = new VoteResponse("fb-123", false, 4L);

        assertThat(response.voted()).isFalse();
        assertThat(response.votesCount()).isEqualTo(4L);
    }
}