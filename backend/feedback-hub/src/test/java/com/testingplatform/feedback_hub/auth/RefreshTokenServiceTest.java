package com.testingplatform.feedback_hub.auth;

import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RefreshTokenService Unit Tests")
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private RefreshTokenService service;
    private User user;

    @BeforeEach
    void setUp() {
        service = new RefreshTokenService(refreshTokenRepository, 604_800_000L);
        user = User.builder()
                .email("test@example.com")
                .password("pwd")
                .fullName("Test User")
                .role(Role.USER)
                .points(0)
                .build();
        user.setId(42L);
    }

    // Helper to compute SHA-256 hex (same algorithm as service)
    private String sha256Hex(String raw) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(bytes);
    }

    @Nested
    @DisplayName("createRefreshToken")
    class CreateRefreshToken {

        @Test
        @DisplayName("should generate token, hash it, and persist entity")
        void shouldGenerateAndPersist() throws Exception {
            when(refreshTokenRepository.save(any(RefreshToken.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            String rawToken = service.createRefreshToken(user);

            assertThat(rawToken).isNotBlank();
            // URL-safe base64 without padding: 32 bytes -> 43 chars
            assertThat(rawToken).hasSize(43);
            assertThat(rawToken).doesNotContain("=", "+", "/");

            ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
            verify(refreshTokenRepository).save(captor.capture());

            RefreshToken saved = captor.getValue();
            assertThat(saved.getUser()).isSameAs(user);
            assertThat(saved.getTokenHash()).isEqualTo(sha256Hex(rawToken));
            assertThat(saved.isRevoked()).isFalse();
            assertThat(saved.getExpiresAt()).isAfter(Instant.now());
        }

        @Test
        @DisplayName("should generate different tokens on each call")
        void shouldGenerateUniqueTokens() {
            when(refreshTokenRepository.save(any(RefreshToken.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            String t1 = service.createRefreshToken(user);
            String t2 = service.createRefreshToken(user);

            assertThat(t1).isNotEqualTo(t2);
        }
    }

    @Nested
    @DisplayName("rotateRefreshToken")
    class RotateRefreshToken {

        @Test
        @DisplayName("should revoke existing token and return it when valid")
        void shouldRevokeAndReturnWhenValid() throws Exception {
            String raw = "some-raw-token";
            RefreshToken existing = RefreshToken.builder()
                    .tokenHash(sha256Hex(raw))
                    .user(user)
                    .expiresAt(Instant.now().plusSeconds(3600))
                    .revoked(false)
                    .build();
            when(refreshTokenRepository.findByTokenHash(sha256Hex(raw)))
                    .thenReturn(Optional.of(existing));
            when(refreshTokenRepository.save(any(RefreshToken.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            RefreshToken result = service.rotateRefreshToken(raw);

            assertThat(result).isSameAs(existing);
            assertThat(result.isRevoked()).isTrue();
            verify(refreshTokenRepository).save(existing);
            verify(refreshTokenRepository, never()).revokeAllActiveByUserId(any());
        }

        @Test
        @DisplayName("should throw when token not found")
        void shouldThrowWhenNotFound() throws Exception {
            String raw = "unknown-token";
            when(refreshTokenRepository.findByTokenHash(sha256Hex(raw)))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.rotateRefreshToken(raw))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Invalid refresh token");

            verify(refreshTokenRepository, never()).save(any());
        }

        @Test
        @DisplayName("should revoke all active tokens and throw when token already revoked")
        void shouldRevokeAllAndThrowWhenAlreadyRevoked() throws Exception {
            String raw = "revoked-token";
            RefreshToken existing = RefreshToken.builder()
                    .tokenHash(sha256Hex(raw))
                    .user(user)
                    .expiresAt(Instant.now().plusSeconds(3600))
                    .revoked(true)
                    .build();
            when(refreshTokenRepository.findByTokenHash(sha256Hex(raw)))
                    .thenReturn(Optional.of(existing));

            assertThatThrownBy(() -> service.rotateRefreshToken(raw))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Refresh token has already been revoked");

            verify(refreshTokenRepository).revokeAllActiveByUserId(42L);
            verify(refreshTokenRepository, never()).save(any());
        }

        @Test
        @DisplayName("should mark revoked and throw when token expired")
        void shouldMarkRevokedAndThrowWhenExpired() throws Exception {
            String raw = "expired-token";
            RefreshToken existing = RefreshToken.builder()
                    .tokenHash(sha256Hex(raw))
                    .user(user)
                    .expiresAt(Instant.now().minusSeconds(60))
                    .revoked(false)
                    .build();
            when(refreshTokenRepository.findByTokenHash(sha256Hex(raw)))
                    .thenReturn(Optional.of(existing));
            when(refreshTokenRepository.save(any(RefreshToken.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            assertThatThrownBy(() -> service.rotateRefreshToken(raw))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Refresh token has expired");

            assertThat(existing.isRevoked()).isTrue();
            verify(refreshTokenRepository).save(existing);
        }
    }

    @Nested
    @DisplayName("revokeToken")
    class RevokeToken {

        @Test
        @DisplayName("should mark token as revoked when found")
        void shouldMarkRevokedWhenFound() throws Exception {
            String raw = "to-revoke";
            RefreshToken existing = RefreshToken.builder()
                    .tokenHash(sha256Hex(raw))
                    .user(user)
                    .expiresAt(Instant.now().plusSeconds(3600))
                    .revoked(false)
                    .build();
            when(refreshTokenRepository.findByTokenHash(sha256Hex(raw)))
                    .thenReturn(Optional.of(existing));
            when(refreshTokenRepository.save(any(RefreshToken.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            service.revokeToken(raw);

            assertThat(existing.isRevoked()).isTrue();
            verify(refreshTokenRepository).save(existing);
        }

        @Test
        @DisplayName("should do nothing when token not found")
        void shouldDoNothingWhenNotFound() throws Exception {
            String raw = "missing";
            when(refreshTokenRepository.findByTokenHash(sha256Hex(raw)))
                    .thenReturn(Optional.empty());

            service.revokeToken(raw);

            verify(refreshTokenRepository, never()).save(any());
        }
    }
}