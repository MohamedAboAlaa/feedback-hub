package com.testingplatform.feedback_hub.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testingplatform.feedback_hub.auth.dto.AuthRequest;
import com.testingplatform.feedback_hub.auth.dto.AuthResponse;
import com.testingplatform.feedback_hub.auth.dto.RefreshTokenRequest;
import com.testingplatform.feedback_hub.common.exception.DuplicateResourceException;
import com.testingplatform.feedback_hub.common.security.JwtUtils;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.dto.UserRegisterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false) // Disable security filters for controller unit tests
@DisplayName("AuthController Web MVC Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    // JwtAuthenticationFilter is a @Component on the classpath and gets picked up
    // by @WebMvcTest's component scan. It requires JwtUtils + UserDetailsService
    // in its constructor, so we provide mocks to satisfy the dependency graph.
    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private AuthResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleResponse = new AuthResponse(
                "access-token",
                "refresh-token",
                "public-1",
                "test@example.com",
                "Test User",
                Role.USER
        );
    }

    @Test
    @DisplayName("POST /register should return 201 with AuthResponse")
    void registerShouldReturn201() throws Exception {
        UserRegisterRequest req = new UserRegisterRequest(
                "new@example.com", "password123", "New User");
        when(authService.register(any())).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.publicId").value("public-1"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.fullName").value("Test User"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(authService).register(req);
    }

    @Test
    @DisplayName("POST /register should return 400 when validation fails")
    void registerShouldReturn400OnValidation() throws Exception {
        UserRegisterRequest req = new UserRegisterRequest("not-an-email", "123", "A");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Input validation failed"))
                .andExpect(jsonPath("$.data.email").exists())
                .andExpect(jsonPath("$.data.password").exists())
                .andExpect(jsonPath("$.data.fullName").exists());

        verifyNoInteractions(authService);
    }

    @Test
    @DisplayName("POST /register should return 409 on duplicate email")
    void registerShouldReturn409OnDuplicate() throws Exception {
        UserRegisterRequest req = new UserRegisterRequest(
                "dup@example.com", "password123", "Dup User");
        when(authService.register(any()))
                .thenThrow(new DuplicateResourceException("User with email [dup@example.com] already exists"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("User with email [dup@example.com] already exists"));
    }

    @Test
    @DisplayName("POST /login should return 200 with AuthResponse")
    void loginShouldReturn200() throws Exception {
        AuthRequest req = new AuthRequest("test@example.com", "password123");
        when(authService.login(any())).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.email").value("test@example.com"));

        verify(authService).login(req);
    }

    @Test
    @DisplayName("POST /login should return 400 when validation fails")
    void loginShouldReturn400OnValidation() throws Exception {
        AuthRequest req = new AuthRequest("", "");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data.email").exists())
                .andExpect(jsonPath("$.data.password").exists());

        verifyNoInteractions(authService);
    }

    @Test
    @DisplayName("POST /login should return 401 on bad credentials")
    void loginShouldReturn401OnBadCredentials() throws Exception {
        AuthRequest req = new AuthRequest("test@example.com", "wrong");
        when(authService.login(any())).thenThrow(new BadCredentialsException("Bad creds"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    @DisplayName("POST /refresh should return 200 with new AuthResponse")
    void refreshShouldReturn200() throws Exception {
        RefreshTokenRequest req = new RefreshTokenRequest("old-refresh");
        when(authService.refresh(any())).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));

        verify(authService).refresh(req);
    }

    @Test
    @DisplayName("POST /refresh should return 400 when token is blank")
    void refreshShouldReturn400WhenBlank() throws Exception {
        RefreshTokenRequest req = new RefreshTokenRequest("");

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data.refreshToken").exists());

        verifyNoInteractions(authService);
    }

    @Test
    @DisplayName("POST /refresh should return 400 when token invalid")
    void refreshShouldReturn400WhenInvalid() throws Exception {
        RefreshTokenRequest req = new RefreshTokenRequest("bad");
        when(authService.refresh(any()))
                .thenThrow(new IllegalArgumentException("Invalid refresh token"));

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid refresh token"));
    }

    @Test
    @DisplayName("POST /logout should return 204")
    void logoutShouldReturn204() throws Exception {
        RefreshTokenRequest req = new RefreshTokenRequest("token");

        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        verify(authService).logout(req);
    }

    @Test
    @DisplayName("POST /logout should return 400 when token is blank")
    void logoutShouldReturn400WhenBlank() throws Exception {
        RefreshTokenRequest req = new RefreshTokenRequest("");

        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }
}