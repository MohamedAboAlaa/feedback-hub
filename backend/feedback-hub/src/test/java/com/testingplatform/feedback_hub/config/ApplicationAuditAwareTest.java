package com.testingplatform.feedback_hub.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ApplicationAuditAware Unit Tests")
class ApplicationAuditAwareTest {

    private ApplicationAuditAware auditAware;

    @BeforeEach
    void setUp() {
        auditAware = new ApplicationAuditAware();
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("should return SYSTEM when no authentication")
    void shouldReturnSystemWhenNoAuth() {
        Optional<String> auditor = auditAware.getCurrentAuditor();

        assertThat(auditor).isPresent().contains("SYSTEM");
    }

    @Test
    @DisplayName("should return SYSTEM when authentication is anonymous")
    void shouldReturnSystemWhenAnonymous() {
        AnonymousAuthenticationToken anonymous = new AnonymousAuthenticationToken(
                "key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));
        SecurityContextHolder.getContext().setAuthentication(anonymous);

        Optional<String> auditor = auditAware.getCurrentAuditor();

        assertThat(auditor).isPresent().contains("SYSTEM");
    }

    @Test
    @DisplayName("should return authentication name when authenticated")
    void shouldReturnNameWhenAuthenticated() {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "test@example.com", null, AuthorityUtils.createAuthorityList("ROLE_USER"));
        SecurityContextHolder.getContext().setAuthentication(auth);

        Optional<String> auditor = auditAware.getCurrentAuditor();

        assertThat(auditor).isPresent().contains("test@example.com");
    }

    @Test
    @DisplayName("should return SYSTEM when authentication is not authenticated")
    void shouldReturnSystemWhenNotAuthenticated() {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "test@example.com", null);
        auth.setAuthenticated(false);
        SecurityContextHolder.getContext().setAuthentication(auth);

        Optional<String> auditor = auditAware.getCurrentAuditor();

        assertThat(auditor).isPresent().contains("SYSTEM");
    }
}