package com.testingplatform.feedback_hub.user;

import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("User Entity Unit Tests")
class UserTest {

    @Test
    @DisplayName("builder should populate all fields with defaults")
    void builderShouldPopulateFieldsWithDefaults() {
        User user = User.builder()
                .email("test@example.com")
                .password("encoded")
                .fullName("Test User")
                .build();

        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getPassword()).isEqualTo("encoded");
        assertThat(user.getFullName()).isEqualTo("Test User");
        assertThat(user.getRole()).isEqualTo(Role.USER);   // @Builder.Default
        assertThat(user.getPoints()).isZero();             // @Builder.Default
    }

    @Test
    @DisplayName("builder should allow overriding defaults")
    void builderShouldAllowOverridingDefaults() {
        User user = User.builder()
                .email("admin@example.com")
                .password("pwd")
                .fullName("Admin")
                .role(Role.ADMIN)
                .points(100)
                .build();

        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
        assertThat(user.getPoints()).isEqualTo(100);
    }

    @Test
    @DisplayName("no-args constructor should leave required fields null but keep defaults")
    void noArgsConstructorShouldLeaveRequiredFieldsNullButKeepDefaults() {
        User user = new User();

        // Required fields (no @Builder.Default) stay null
        assertThat(user.getEmail()).isNull();
        assertThat(user.getPassword()).isNull();
        assertThat(user.getFullName()).isNull();

        // Fields with @Builder.Default get their default values
        assertThat(user.getRole()).isEqualTo(Role.USER);
        assertThat(user.getPoints()).isZero();
    }

    @Test
    @DisplayName("all-args constructor should set all fields")
    void allArgsConstructorShouldSetFields() {
        User user = new User(
                "a@b.com", "pwd", "Full Name", Role.ADMIN, 50
        );

        assertThat(user.getEmail()).isEqualTo("a@b.com");
        assertThat(user.getPassword()).isEqualTo("pwd");
        assertThat(user.getFullName()).isEqualTo("Full Name");
        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
        assertThat(user.getPoints()).isEqualTo(50);
    }

    @Test
    @DisplayName("setters should work")
    void settersShouldWork() {
        User user = new User();

        user.setEmail("x@y.com");
        user.setPassword("pwd");
        user.setFullName("X Y");
        user.setRole(Role.ADMIN);
        user.setPoints(10);

        assertThat(user.getEmail()).isEqualTo("x@y.com");
        assertThat(user.getPassword()).isEqualTo("pwd");
        assertThat(user.getFullName()).isEqualTo("X Y");
        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
        assertThat(user.getPoints()).isEqualTo(10);
    }
}