package com.testingplatform.feedback_hub.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CorsConfig Unit Tests")
class CorsConfigTest {

    private CorsConfig corsConfig;

    @BeforeEach
    void setUp() {
        corsConfig = new CorsConfig();
    }

    @Test
    @DisplayName("corsConfigurationSource should allow expected origins")
    void corsShouldAllowExpectedOrigins() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource();

        assertThat(source).isInstanceOf(UrlBasedCorsConfigurationSource.class);
        CorsConfiguration cors = ((UrlBasedCorsConfigurationSource) source)
                .getCorsConfiguration(new MockHttpServletRequest());

        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedOrigins()).containsExactly("http://localhost:3000");
    }

    @Test
    @DisplayName("corsConfigurationSource should allow expected methods")
    void corsShouldAllowExpectedMethods() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource();
        CorsConfiguration cors = ((UrlBasedCorsConfigurationSource) source)
                .getCorsConfiguration(new MockHttpServletRequest());

        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedMethods()).containsExactlyInAnyOrder(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        );
    }

    @Test
    @DisplayName("corsConfigurationSource should allow credentials and expose Authorization")
    void corsShouldAllowCredentialsAndExposeAuthHeader() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource();
        CorsConfiguration cors = ((UrlBasedCorsConfigurationSource) source)
                .getCorsConfiguration(new MockHttpServletRequest());

        assertThat(cors).isNotNull();
        assertThat(cors.getAllowCredentials()).isTrue();
        assertThat(cors.getExposedHeaders()).containsExactly("Authorization");
        assertThat(cors.getMaxAge()).isEqualTo(3600L);
    }

    @Test
    @DisplayName("corsConfigurationSource should allow expected headers")
    void corsShouldAllowExpectedHeaders() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource();
        CorsConfiguration cors = ((UrlBasedCorsConfigurationSource) source)
                .getCorsConfiguration(new MockHttpServletRequest());

        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedHeaders()).contains(
                "Authorization", "Content-Type", "Accept", "Origin"
        );
    }
}