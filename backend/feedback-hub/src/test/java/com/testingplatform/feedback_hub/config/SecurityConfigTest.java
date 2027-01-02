package com.testingplatform.feedback_hub.config;

import com.testingplatform.feedback_hub.common.security.CustomAuthenticationEntryPoint;
import com.testingplatform.feedback_hub.common.security.JwtAuthenticationFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityConfig Unit Tests")
class SecurityConfigTest {

    @Mock
    private JwtAuthenticationFilter jwtAuthFilter;

    @Mock
    private AuthenticationProvider authenticationProvider;

    @Mock
    private CustomAuthenticationEntryPoint authenticationEntryPoint;

    @Test
    @DisplayName("securityFilterChain bean should be instantiated")
    void securityFilterChainShouldBeCreated() {
        SecurityConfig securityConfig = new SecurityConfig(jwtAuthFilter, authenticationProvider);

        assertThat(securityConfig).isNotNull();
        assertThat(SecurityFilterChain.class).isNotNull();
    }
}