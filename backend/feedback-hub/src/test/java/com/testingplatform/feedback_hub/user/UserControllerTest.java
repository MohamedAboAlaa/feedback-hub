package com.testingplatform.feedback_hub.user;

import com.testingplatform.feedback_hub.common.exception.ResourceNotFoundException;
import com.testingplatform.feedback_hub.common.security.JwtUtils;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.dto.UserPublicResponse;
import com.testingplatform.feedback_hub.user.dto.UserResponse;
import com.testingplatform.feedback_hub.user.security.SecurityUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("UserController Web MVC Tests")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private User currentUserEntity;
    private SecurityUser currentSecurityUser;

    @BeforeEach
    void setUp() {
        currentUserEntity = User.builder()
                .email("me@example.com")
                .password("pwd")
                .fullName("Me User")
                .role(Role.USER)
                .points(5)
                .build();
        currentUserEntity.setPublicId("pub-me");
        currentSecurityUser = new SecurityUser(currentUserEntity);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("GET /me should return current user profile")
    void getCurrentUserShouldReturnProfile() throws Exception {
        LocalDateTime created = LocalDateTime.of(2024, 1, 15, 10, 30);
        UserResponse response = new UserResponse(
                "pub-me", "me@example.com", "Me User", Role.USER, 5, created);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        currentSecurityUser, null, currentSecurityUser.getAuthorities()));

        when(userService.getUserByPublicId("pub-me")).thenReturn(response);

        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicId").value("pub-me"))
                .andExpect(jsonPath("$.email").value("me@example.com"))
                .andExpect(jsonPath("$.fullName").value("Me User"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.points").value(5))
                .andExpect(jsonPath("$.createdAt").exists());

        verify(userService).getUserByPublicId("pub-me");
    }

    @Test
    @DisplayName("GET /{publicId} should return public user response")
    void getUserByPublicIdShouldReturnPublicResponse() throws Exception {
        UserPublicResponse response = new UserPublicResponse(
                "pub-123", "Public Name", Role.USER, 20);
        when(userService.getPublicUserByPublicId("pub-123")).thenReturn(response);

        mockMvc.perform(get("/api/v1/users/pub-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicId").value("pub-123"))
                .andExpect(jsonPath("$.fullName").value("Public Name"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.points").value(20));

        verify(userService).getPublicUserByPublicId("pub-123");
    }

    @Test
    @DisplayName("GET /{publicId} should return 404 when user not found")
    void getUserByPublicIdShouldReturn404WhenNotFound() throws Exception {
        when(userService.getPublicUserByPublicId("missing"))
                .thenThrow(new ResourceNotFoundException("User not found with id: missing"));

        mockMvc.perform(get("/api/v1/users/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("User not found with id: missing"));
    }

    @Test
    @DisplayName("GET /me should return 404 when user service throws")
    void getCurrentUserShouldReturn404WhenServiceThrows() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        currentSecurityUser, null, currentSecurityUser.getAuthorities()));

        when(userService.getUserByPublicId(anyString()))
                .thenThrow(new ResourceNotFoundException("User not found with publicId: pub-me"));

        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}