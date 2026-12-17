package com.testingplatform.feedback_hub.user;

import com.testingplatform.feedback_hub.common.exception.ResourceNotFoundException;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.dto.UserPublicResponse;
import com.testingplatform.feedback_hub.user.dto.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User regularUser;
    private User adminUser;

    @BeforeEach
    void setUp() {
        LocalDateTime created = LocalDateTime.of(2024, 1, 15, 10, 30);

        regularUser = User.builder()
                .email("user@example.com")
                .password("encoded")
                .fullName("Regular User")
                .role(Role.USER)
                .points(10)
                .build();
        regularUser.setPublicId("pub-user");
        regularUser.setCreatedAt(created);

        adminUser = User.builder()
                .email("admin@example.com")
                .password("encoded")
                .fullName("Admin User")
                .role(Role.ADMIN)
                .points(0)
                .build();
        adminUser.setPublicId("pub-admin");
        adminUser.setCreatedAt(created);
    }

    @Nested
    @DisplayName("getUserByPublicId")
    class GetUserByPublicId {

        @Test
        @DisplayName("should return UserResponse when user exists")
        void shouldReturnUserResponse() {
            when(userRepository.findByPublicId("pub-user")).thenReturn(Optional.of(regularUser));

            UserResponse response = userService.getUserByPublicId("pub-user");

            assertThat(response.publicId()).isEqualTo("pub-user");
            assertThat(response.email()).isEqualTo("user@example.com");
            assertThat(response.fullName()).isEqualTo("Regular User");
            assertThat(response.role()).isEqualTo(Role.USER);
            assertThat(response.points()).isEqualTo(10);
            assertThat(response.createdAt()).isEqualTo(regularUser.getCreatedAt());
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when user not found")
        void shouldThrowWhenNotFound() {
            when(userRepository.findByPublicId("missing")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.getUserByPublicId("missing"))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("User not found with publicId: missing");
        }
    }

    @Nested
    @DisplayName("getPublicUserByPublicId")
    class GetPublicUserByPublicId {

        @Test
        @DisplayName("should return UserPublicResponse for regular user")
        void shouldReturnPublicResponseForRegularUser() {
            when(userRepository.findByPublicId("pub-user")).thenReturn(Optional.of(regularUser));

            UserPublicResponse response = userService.getPublicUserByPublicId("pub-user");

            assertThat(response.publicId()).isEqualTo("pub-user");
            assertThat(response.fullName()).isEqualTo("Regular User");
            assertThat(response.role()).isEqualTo(Role.USER);
            assertThat(response.points()).isEqualTo(10);
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when user not found")
        void shouldThrowWhenNotFound() {
            when(userRepository.findByPublicId("missing")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.getPublicUserByPublicId("missing"))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("User not found with id: missing");
        }

        @Test
        @DisplayName("should hide admin users by throwing ResourceNotFoundException")
        void shouldHideAdminUsers() {
            when(userRepository.findByPublicId("pub-admin")).thenReturn(Optional.of(adminUser));

            assertThatThrownBy(() -> userService.getPublicUserByPublicId("pub-admin"))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("User not found with id: pub-admin");
        }
    }

    @Nested
    @DisplayName("getUserEntityByPublicId")
    class GetUserEntityByPublicId {

        @Test
        @DisplayName("should return User entity when found")
        void shouldReturnEntity() {
            when(userRepository.findByPublicId("pub-user")).thenReturn(Optional.of(regularUser));

            User result = userService.getUserEntityByPublicId("pub-user");

            assertThat(result).isSameAs(regularUser);
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when not found")
        void shouldThrowWhenNotFound() {
            when(userRepository.findByPublicId("missing")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.getUserEntityByPublicId("missing"))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("User not found with publicId: missing");
        }
    }
}