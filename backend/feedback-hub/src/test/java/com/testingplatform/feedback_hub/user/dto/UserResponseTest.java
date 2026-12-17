package com.testingplatform.feedback_hub.user.dto;

import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("UserResponse DTO Unit Tests")
class UserResponseTest {

    @Test
    @DisplayName("fromEntity should map all fields")
    void fromEntityShouldMapAllFields() {
        LocalDateTime created = LocalDateTime.of(2024, 1, 15, 10, 30);
        User user = User.builder()
                .email("test@example.com")
                .password("pwd")
                .fullName("Test User")
                .role(Role.USER)
                .points(25)
                .build();
        user.setPublicId("pub-123");
        user.setCreatedAt(created);

        UserResponse response = UserResponse.fromEntity(user);

        assertThat(response.publicId()).isEqualTo("pub-123");
        assertThat(response.email()).isEqualTo("test@example.com");
        assertThat(response.fullName()).isEqualTo("Test User");
        assertThat(response.role()).isEqualTo(Role.USER);
        assertThat(response.points()).isEqualTo(25);
        assertThat(response.createdAt()).isEqualTo(created);
    }

    @Test
    @DisplayName("fromEntity should preserve null createdAt")
    void fromEntityShouldPreserveNullCreatedAt() {
        User user = User.builder()
                .email("a@b.com")
                .password("pwd")
                .fullName("A B")
                .build();

        UserResponse response = UserResponse.fromEntity(user);

        assertThat(response.createdAt()).isNull();
    }
}