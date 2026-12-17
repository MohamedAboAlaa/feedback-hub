package com.testingplatform.feedback_hub.auth;

import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RefreshToken Entity Unit Tests")
class RefreshTokenTest {

    @Test
    @DisplayName("builder should populate all fields")
    void builderShouldPopulateFields() {
        User user = User.builder().email("a@b.com").password("p").fullName("A").role(Role.USER).points(0).build();
        Instant expires = Instant.now().plusSeconds(3600);

        RefreshToken token = RefreshToken.builder()
                .tokenHash("hash-123")
                .user(user)
                .expiresAt(expires)
                .revoked(false)
                .build();

        assertThat(token.getTokenHash()).isEqualTo("hash-123");
        assertThat(token.getUser()).isSameAs(user);
        assertThat(token.getExpiresAt()).isEqualTo(expires);
        assertThat(token.isRevoked()).isFalse();
    }

    @Test
    @DisplayName("revoked should default to false")
    void revokedShouldDefaultToFalse() {
        RefreshToken token = new RefreshToken();

        assertThat(token.isRevoked()).isFalse();
    }

    @Test
    @DisplayName("onCreate should set createdAt when null")
    void onCreateShouldSetCreatedAtWhenNull() {
        RefreshToken token = new RefreshToken();
        assertThat(token.getCreatedAt()).isNull();

        token.onCreate();

        assertThat(token.getCreatedAt()).isNotNull();
        assertThat(token.getCreatedAt()).isBeforeOrEqualTo(Instant.now());
    }

    @Test
    @DisplayName("onCreate should not overwrite existing createdAt")
    void onCreateShouldNotOverwriteExisting() {
        Instant existing = Instant.parse("2024-01-01T00:00:00Z");
        RefreshToken token = new RefreshToken();
        token.setCreatedAt(existing);

        token.onCreate();

        assertThat(token.getCreatedAt()).isEqualTo(existing);
    }

    @Test
    @DisplayName("setters should work")
    void settersShouldWork() {
        RefreshToken token = new RefreshToken();
        User user = new User();
        Instant expires = Instant.now();

        token.setId(1L);
        token.setTokenHash("h");
        token.setUser(user);
        token.setExpiresAt(expires);
        token.setRevoked(true);

        assertThat(token.getId()).isEqualTo(1L);
        assertThat(token.getTokenHash()).isEqualTo("h");
        assertThat(token.getUser()).isSameAs(user);
        assertThat(token.getExpiresAt()).isEqualTo(expires);
        assertThat(token.isRevoked()).isTrue();
    }
}