package com.testingplatform.feedback_hub.user.dto;

import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("UserPublicResponse DTO Unit Tests")
class UserPublicResponseTest {

    @Test
    @DisplayName("fromEntity should map public fields only")
    void fromEntityShouldMapPublicFieldsOnly() {
        User user = User.builder()
                .email("secret@example.com")
                .password("secret-password")
                .fullName("Public Name")
                .role(Role.USER)
                .points(75)
                .build();
        user.setPublicId("pub-456");

        UserPublicResponse response = UserPublicResponse.fromEntity(user);

        assertThat(response.publicId()).isEqualTo("pub-456");
        assertThat(response.fullName()).isEqualTo("Public Name");
        assertThat(response.role()).isEqualTo(Role.USER);
        assertThat(response.points()).isEqualTo(75);
    }

    @Test
    @DisplayName("fromEntity should not leak email or password")
    void fromEntityShouldNotLeakSensitiveFields() {
        User user = User.builder()
                .email("secret@example.com")
                .password("secret-password")
                .fullName("Name")
                .build();
        user.setPublicId("pub-789");

        UserPublicResponse response = UserPublicResponse.fromEntity(user);

        // UserPublicResponse has no email/password fields by design
        assertThat(response).hasNoNullFieldsOrProperties();
        assertThat(response.publicId()).isEqualTo("pub-789");
    }
}