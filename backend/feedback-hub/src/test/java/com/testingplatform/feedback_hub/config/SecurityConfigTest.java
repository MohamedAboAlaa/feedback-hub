package com.testingplatform.feedback_hub.config;

import com.testingplatform.feedback_hub.common.security.JwtAuthenticationFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityConfig Unit Tests")
class SecurityConfigTest {

    @Mock
    private JwtAuthenticationFilter jwtAuthFilter;

    @Mock
    private AuthenticationProvider authenticationProvider;

    private SecurityConfig securityConfig;

    @BeforeEach
    void setUp() {
        securityConfig = new SecurityConfig(jwtAuthFilter, authenticationProvider);
    }

    @Test
    @DisplayName("corsConfigurationSource should allow expected origins")
    void corsShouldAllowExpectedOrigins() {
        CorsConfigurationSource source = securityConfig.corsConfigurationSource();

        assertThat(source).isInstanceOf(UrlBasedCorsConfigurationSource.class);
        CorsConfiguration cors = ((UrlBasedCorsConfigurationSource) source)
                .getCorsConfiguration(new org.springframework.mock.web.MockHttpServletRequest());

        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedOrigins()).containsExactlyInAnyOrder(
                "http://localhost:3000",
                "http://localhost:5173",
                "http://localhost:4200"
        );
    }

    @Test
    @DisplayName("corsConfigurationSource should allow expected methods")
    void corsShouldAllowExpectedMethods() {
        CorsConfigurationSource source = securityConfig.corsConfigurationSource();
        CorsConfiguration cors = ((UrlBasedCorsConfigurationSource) source)
                .getCorsConfiguration(new org.springframework.mock.web.MockHttpServletRequest());

        assertThat(cors.getAllowedMethods()).containsExactlyInAnyOrder(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        );
    }

    @Test
    @DisplayName("corsConfigurationSource should allow credentials and expose Authorization")
    void corsShouldAllowCredentialsAndExposeAuthHeader() {
        CorsConfigurationSource source = securityConfig.corsConfigurationSource();
        CorsConfiguration cors = ((UrlBasedCorsConfigurationSource) source)
                .getCorsConfiguration(new org.springframework.mock.web.MockHttpServletRequest());

        assertThat(cors.getAllowCredentials()).isTrue();
        assertThat(cors.getExposedHeaders()).containsExactly("Authorization");
        assertThat(cors.getMaxAge()).isEqualTo(3600L);
    }

    @Test
    @DisplayName("corsConfigurationSource should allow expected headers")
    void corsShouldAllowExpectedHeaders() {
        CorsConfigurationSource source = securityConfig.corsConfigurationSource();
        CorsConfiguration cors = ((UrlBasedCorsConfigurationSource) source)
                .getCorsConfiguration(new org.springframework.mock.web.MockHttpServletRequest());

        assertThat(cors.getAllowedHeaders()).contains(
                "Authorization", "Content-Type", "Accept", "Origin"
        );
    }
}