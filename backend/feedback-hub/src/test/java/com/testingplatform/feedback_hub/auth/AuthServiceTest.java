package com.testingplatform.feedback_hub.auth;

import com.testingplatform.feedback_hub.auth.dto.AuthRequest;
import com.testingplatform.feedback_hub.auth.dto.AuthResponse;
import com.testingplatform.feedback_hub.auth.dto.RefreshTokenRequest;
import com.testingplatform.feedback_hub.common.exception.DuplicateResourceException;
import com.testingplatform.feedback_hub.common.exception.ResourceNotFoundException;
import com.testingplatform.feedback_hub.common.security.JwtUtils;
import com.testingplatform.feedback_hub.user.UserRepository;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.dto.UserRegisterRequest;
import com.testingplatform.feedback_hub.user.security.SecurityUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtils jwtUtils;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthService authService;

    private User existingUser;

    @BeforeEach
    void setUp() {
        existingUser = User.builder()
                .email("test@example.com")
                .password("encoded-password")
                .fullName("Test User")
                .role(Role.USER)
                .points(0)
                .build();
        existingUser.setId(1L);
        existingUser.setPublicId("public-id-1");
    }

    @Nested
    @DisplayName("register")
    class Register {

        @Test
        @DisplayName("should register new user and return auth response")
        void shouldRegisterNewUser() {
            UserRegisterRequest req = new UserRegisterRequest(
                    "new@example.com", "password123", "New User");

            when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId(2L);
                u.setPublicId("new-public-id");
                return u;
            });
            when(jwtUtils.generateToken(anyMap(), any(SecurityUser.class))).thenReturn("access-token");
            when(refreshTokenService.createRefreshToken(any(User.class))).thenReturn("refresh-token");

            AuthResponse response = authService.register(req);

            assertThat(response.accessToken()).isEqualTo("access-token");
            assertThat(response.refreshToken()).isEqualTo("refresh-token");
            assertThat(response.publicId()).isEqualTo("new-public-id");
            assertThat(response.email()).isEqualTo("new@example.com");
            assertThat(response.fullName()).isEqualTo("New User");
            assertThat(response.role()).isEqualTo(Role.USER);

            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(captor.capture());
            User saved = captor.getValue();
            assertThat(saved.getEmail()).isEqualTo("new@example.com");
            assertThat(saved.getPassword()).isEqualTo("encoded");
            assertThat(saved.getFullName()).isEqualTo("New User");
            assertThat(saved.getRole()).isEqualTo(Role.USER);
            assertThat(saved.getPoints()).isZero();
        }

        @Test
        @DisplayName("should throw DuplicateResourceException when email exists")
        void shouldThrowWhenEmailExists() {
            UserRegisterRequest req = new UserRegisterRequest(
                    "existing@example.com", "password123", "Existing");

            when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

            assertThatThrownBy(() -> authService.register(req))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessage("User with email [existing@example.com] already exists");

            verify(userRepository, never()).save(any());
            verifyNoInteractions(jwtUtils, refreshTokenService);
        }
    }

    @Nested
    @DisplayName("login")
    class Login {

        @Test
        @DisplayName("should authenticate and return auth response")
        void shouldLoginSuccessfully() {
            AuthRequest req = new AuthRequest("test@example.com", "password123");
            when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(existingUser));
            when(jwtUtils.generateToken(anyMap(), any(SecurityUser.class))).thenReturn("access");
            when(refreshTokenService.createRefreshToken(existingUser)).thenReturn("refresh");

            AuthResponse response = authService.login(req);

            assertThat(response.accessToken()).isEqualTo("access");
            assertThat(response.refreshToken()).isEqualTo("refresh");
            assertThat(response.publicId()).isEqualTo("public-id-1");
            assertThat(response.email()).isEqualTo("test@example.com");
            assertThat(response.fullName()).isEqualTo("Test User");
            assertThat(response.role()).isEqualTo(Role.USER);

            verify(authenticationManager).authenticate(
                    new UsernamePasswordAuthenticationToken("test@example.com", "password123"));
        }

        @Test
        @DisplayName("should propagate AuthenticationException from AuthenticationManager")
        void shouldPropagateAuthException() {
            AuthRequest req = new AuthRequest("test@example.com", "wrong");
            when(authenticationManager.authenticate(any()))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            assertThatThrownBy(() -> authService.login(req))
                    .isInstanceOf(BadCredentialsException.class);

            verify(userRepository, never()).findByEmail(any());
            verifyNoInteractions(jwtUtils, refreshTokenService);
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when user disappears after auth")
        void shouldThrowWhenUserNotFoundAfterAuth() {
            AuthRequest req = new AuthRequest("ghost@example.com", "password123");
            when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.login(req))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("User not found with email : 'ghost@example.com'");
        }
    }

    @Nested
    @DisplayName("refresh")
    class Refresh {

        @Test
        @DisplayName("should rotate token and return new auth response")
        void shouldRefreshSuccessfully() {
            RefreshTokenRequest req = new RefreshTokenRequest("old-refresh-token");
            RefreshToken rotated = RefreshToken.builder()
                    .tokenHash("hash")
                    .user(existingUser)
                    .revoked(true)
                    .build();

            when(refreshTokenService.rotateRefreshToken("old-refresh-token")).thenReturn(rotated);
            when(jwtUtils.generateToken(anyMap(), any(SecurityUser.class))).thenReturn("new-access");
            when(refreshTokenService.createRefreshToken(existingUser)).thenReturn("new-refresh");

            AuthResponse response = authService.refresh(req);

            assertThat(response.accessToken()).isEqualTo("new-access");
            assertThat(response.refreshToken()).isEqualTo("new-refresh");
            assertThat(response.email()).isEqualTo("test@example.com");
            assertThat(response.publicId()).isEqualTo("public-id-1");
        }

        @Test
        @DisplayName("should propagate IllegalArgumentException from RefreshTokenService")
        void shouldPropagateRefreshError() {
            RefreshTokenRequest req = new RefreshTokenRequest("bad-token");
            when(refreshTokenService.rotateRefreshToken("bad-token"))
                    .thenThrow(new IllegalArgumentException("Invalid refresh token"));

            assertThatThrownBy(() -> authService.refresh(req))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Invalid refresh token");

            verifyNoInteractions(jwtUtils);
        }
    }

    @Nested
    @DisplayName("logout")
    class Logout {

        @Test
        @DisplayName("should delegate to RefreshTokenService.revokeToken")
        void shouldRevokeToken() {
            RefreshTokenRequest req = new RefreshTokenRequest("token");

            authService.logout(req);

            verify(refreshTokenService).revokeToken("token");
        }
    }

    @Nested
    @DisplayName("generateAuthResponse (via register/login)")
    class GenerateAuthResponse {

        @Test
        @DisplayName("should include publicId and role as extra JWT claims")
        void shouldIncludeExtraClaims() {
            when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(existingUser));
            when(jwtUtils.generateToken(anyMap(), any(SecurityUser.class))).thenReturn("access");
            when(refreshTokenService.createRefreshToken(existingUser)).thenReturn("refresh");

            authService.login(new AuthRequest("test@example.com", "pwd"));

            ArgumentCaptor<Map<String, Object>> claimsCaptor = ArgumentCaptor.forClass(Map.class);
            verify(jwtUtils).generateToken(claimsCaptor.capture(), any(SecurityUser.class));

            assertThat(claimsCaptor.getValue())
                    .containsEntry("publicId", "public-id-1")
                    .containsEntry("role", "USER");
        }

        @Test
        @DisplayName("should wrap User in SecurityUser when generating token")
        void shouldWrapUserInSecurityUser() {
            when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(existingUser));
            when(jwtUtils.generateToken(anyMap(), any(SecurityUser.class))).thenReturn("access");
            when(refreshTokenService.createRefreshToken(existingUser)).thenReturn("refresh");

            authService.login(new AuthRequest("test@example.com", "pwd"));

            ArgumentCaptor<SecurityUser> userCaptor = ArgumentCaptor.forClass(SecurityUser.class);
            verify(jwtUtils).generateToken(anyMap(), userCaptor.capture());

            assertThat(userCaptor.getValue().getUser()).isSameAs(existingUser);
        }
    }
}