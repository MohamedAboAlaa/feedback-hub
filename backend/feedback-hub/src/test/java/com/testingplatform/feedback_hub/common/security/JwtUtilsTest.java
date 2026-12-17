package com.testingplatform.feedback_hub.common.security;

import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.security.SecurityUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JwtUtils Unit Tests")
class JwtUtilsTest {

    // 32-byte key encoded in Base64 (valid for HS256)
    private static final String SECRET_KEY =
            "dGVzdC1zZWNyZXQta2V5LWZvci1qd3QtdW5pdC10ZXN0cy0xMjM0NTY3ODkw";

    private JwtUtils jwtUtils;
    private SecurityUser userDetails;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "secretKey", SECRET_KEY);
        ReflectionTestUtils.setField(jwtUtils, "jwtExpiration", 900_000L); // 15 min

        User user = User.builder()
                .email("test@example.com")
                .password("encoded-password")
                .fullName("Test User")
                .role(Role.USER)
                .points(0)
                .build();
        userDetails = new SecurityUser(user);
    }

    @Nested
    @DisplayName("Token Generation")
    class TokenGeneration {

        @Test
        @DisplayName("should generate token with default claims")
        void shouldGenerateToken() {
            String token = jwtUtils.generateToken(userDetails);

            assertThat(token).isNotBlank();
            assertThat(token.split("\\.")).hasSize(3); // header.payload.signature
            assertThat(jwtUtils.extractEmail(token)).isEqualTo("test@example.com");
        }

        @Test
        @DisplayName("should generate token with extra claims")
        void shouldGenerateTokenWithExtraClaims() {
            Map<String, Object> claims = new HashMap<>();
            claims.put("publicId", "public-123");
            claims.put("role", "ADMIN");

            String token = jwtUtils.generateToken(claims, userDetails);

            String publicId = jwtUtils.extractClaim(token, c -> c.get("publicId", String.class));
            String role = jwtUtils.extractClaim(token, c -> c.get("role", String.class));

            assertThat(publicId).isEqualTo("public-123");
            assertThat(role).isEqualTo("ADMIN");
        }
    }

    @Nested
    @DisplayName("Claim Extraction")
    class ClaimExtraction {

        @Test
        @DisplayName("should extract email as subject")
        void shouldExtractEmail() {
            String token = jwtUtils.generateToken(userDetails);

            assertThat(jwtUtils.extractEmail(token)).isEqualTo("test@example.com");
        }

        @Test
        @DisplayName("should extract custom claim via resolver")
        void shouldExtractClaimViaResolver() {
            Map<String, Object> claims = new HashMap<>();
            claims.put("custom", "value");
            String token = jwtUtils.generateToken(claims, userDetails);

            String result = jwtUtils.extractClaim(token, c -> c.get("custom", String.class));

            assertThat(result).isEqualTo("value");
        }

        @Test
        @DisplayName("should extract expiration date")
        void shouldExtractExpiration() {
            String token = jwtUtils.generateToken(userDetails);

            Date expiration = jwtUtils.extractClaim(token, Claims::getExpiration);

            assertThat(expiration).isAfter(new Date());
        }
    }

    @Nested
    @DisplayName("Token Validation")
    class TokenValidation {

        @Test
        @DisplayName("should return true for valid token")
        void shouldReturnTrueForValidToken() {
            String token = jwtUtils.generateToken(userDetails);

            assertThat(jwtUtils.isTokenValid(token, userDetails)).isTrue();
        }

        @Test
        @DisplayName("should return false when email does not match")
        void shouldReturnFalseWhenEmailDoesNotMatch() {
            String token = jwtUtils.generateToken(userDetails);

            User otherUser = User.builder()
                    .email("other@example.com")
                    .password("pwd")
                    .fullName("Other")
                    .role(Role.USER)
                    .build();
            SecurityUser otherDetails = new SecurityUser(otherUser);

            assertThat(jwtUtils.isTokenValid(token, otherDetails)).isFalse();
        }

        @Test
        @DisplayName("should return false for expired token")
        void shouldReturnFalseForExpiredToken() {
            // Force a negative/zero expiration so token is immediately expired
            ReflectionTestUtils.setField(jwtUtils, "jwtExpiration", -1000L);
            String token = jwtUtils.generateToken(userDetails);

            assertThat(jwtUtils.isTokenValid(token, userDetails)).isFalse();
        }

        @Test
        @DisplayName("should throw on malformed token")
        void shouldThrowOnMalformedToken() {
            assertThatThrownBy(() -> jwtUtils.extractEmail("not.a.valid.token"))
                    .isInstanceOf(JwtException.class);
        }

        @Test
        @DisplayName("should throw on token signed with different key")
        void shouldThrowOnTokenSignedWithDifferentKey() {
            JwtUtils otherJwtUtils = new JwtUtils();
            ReflectionTestUtils.setField(otherJwtUtils, "secretKey",
                    "YW5vdGhlci1zZWNyZXQta2V5LWZvci1qd3QtdW5pdC10ZXN0cy0xMjM0NTY3OA==");
            ReflectionTestUtils.setField(otherJwtUtils, "jwtExpiration", 900_000L);

            String tokenFromOther = otherJwtUtils.generateToken(userDetails);

            assertThatThrownBy(() -> jwtUtils.extractEmail(tokenFromOther))
                    .isInstanceOf(JwtException.class);
        }
    }
}