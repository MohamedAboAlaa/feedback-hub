package com.testingplatform.feedback_hub.config;

import com.testingplatform.feedback_hub.user.UserRepository;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.security.SecurityUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ApplicationConfig Unit Tests")
class ApplicationConfigTest {

    @Mock
    private UserRepository userRepository;

    private ApplicationConfig config;

    @BeforeEach
    void setUp() {
        config = new ApplicationConfig(userRepository);
    }

    @Test
    @DisplayName("userDetailsService should return SecurityUser when user exists")
    void userDetailsServiceShouldReturnSecurityUser() {
        User user = User.builder()
                .email("test@example.com")
                .password("encoded")
                .fullName("Test User")
                .role(Role.USER)
                .points(0)
                .build();
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        UserDetailsService service = config.userDetailsService();
        UserDetails result = service.loadUserByUsername("test@example.com");

        assertThat(result).isInstanceOf(SecurityUser.class);
        assertThat(result.getUsername()).isEqualTo("test@example.com");
        assertThat(result.getPassword()).isEqualTo("encoded");
        assertThat(result.getAuthorities())
                .extracting("authority")
                .containsExactly("USER");
    }

    @Test
    @DisplayName("userDetailsService should throw UsernameNotFoundException when user missing")
    void userDetailsServiceShouldThrowWhenUserMissing() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        UserDetailsService service = config.userDetailsService();

        assertThatThrownBy(() -> service.loadUserByUsername("missing@example.com"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("missing@example.com");
    }

    @Test
    @DisplayName("authenticationProvider should be DaoAuthenticationProvider with delegating encoder")
    void authenticationProviderShouldBeConfigured() {
        PasswordEncoder passwordEncoder = config.passwordEncoder();
        String encodedPassword = passwordEncoder.encode("password123");

        User user = User.builder()
                .email("test@example.com")
                .password(encodedPassword)
                .fullName("Test User")
                .role(Role.USER)
                .build();

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        UserDetailsService userDetailsService = config.userDetailsService();
        UserDetailsPasswordService passwordService = config.userDetailsPasswordService(passwordEncoder);

        AuthenticationProvider provider = config.authenticationProvider(
                userDetailsService,
                passwordEncoder,
                passwordService
        );

        assertThat(provider).isInstanceOf(DaoAuthenticationProvider.class);

        Authentication auth = provider.authenticate(
                new UsernamePasswordAuthenticationToken("test@example.com", "password123")
        );

        assertThat(auth.isAuthenticated()).isTrue();
        assertThat(encodedPassword).startsWith("{bcrypt}$2");
        verify(userRepository, atLeastOnce()).findByEmail("test@example.com");
    }

    @Test
    @DisplayName("passwordEncoder should be DelegatingPasswordEncoder using bcrypt")
    void passwordEncoderShouldBeBCrypt() {
        PasswordEncoder encoder = config.passwordEncoder();

        assertThat(encoder).isNotNull();
        String encoded = encoder.encode("secret");
        assertThat(encoded).startsWith("{bcrypt}$2");
        assertThat(encoder.matches("secret", encoded)).isTrue();
        assertThat(encoder.matches("wrong", encoded)).isFalse();
    }

    @Test
    @DisplayName("authenticationManager should delegate to AuthenticationConfiguration")
    void authenticationManagerShouldDelegate() throws Exception {
        AuthenticationConfiguration authConfig = mock(AuthenticationConfiguration.class);
        AuthenticationManager manager = mock(AuthenticationManager.class);
        when(authConfig.getAuthenticationManager()).thenReturn(manager);

        AuthenticationManager result = config.authenticationManager(authConfig);

        assertThat(result).isSameAs(manager);
        verify(authConfig).getAuthenticationManager();
    }
}