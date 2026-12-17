package com.testingplatform.feedback_hub.feedback;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testingplatform.feedback_hub.common.security.JwtUtils;
import com.testingplatform.feedback_hub.feedback.controller.FeedbackController;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackType;
import com.testingplatform.feedback_hub.feedback.dto.*;
import com.testingplatform.feedback_hub.feedback.service.FeedbackService;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.dto.UserPublicResponse;
import com.testingplatform.feedback_hub.user.security.SecurityUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FeedbackController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("FeedbackController Web MVC Tests")
class FeedbackControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private FeedbackService feedbackService;
    @MockitoBean private JwtUtils jwtUtils;
    @MockitoBean private UserDetailsService userDetailsService;

    private User currentUser;
    private SecurityUser securityUser;
    private FeedbackResponse sampleResponse;

    @BeforeEach
    void setUp() {
        currentUser = User.builder()
                .email("tester@example.com").password("p").fullName("Tester")
                .role(Role.USER).points(0).build();
        currentUser.setId(1L);
        currentUser.setPublicId("tester-pub");
        securityUser = new SecurityUser(currentUser);

        sampleResponse = new FeedbackResponse(
                "fb-pub", "Bug title", "A detailed bug description",
                FeedbackType.BUG, FeedbackStatus.OPEN,
                "proj-pub", "My Project",
                new UserPublicResponse("tester-pub", "Tester", Role.USER, 0),
                LocalDateTime.of(2024, 1, 15, 10, 30),
                null, 0L, false
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        securityUser, null, securityUser.getAuthorities()));
    }

    @Test
    @DisplayName("POST /projects/{id}/feedbacks should create feedback")
    void createFeedbackShouldReturn201() throws Exception {
        authenticate();
        CreateFeedbackRequest req = new CreateFeedbackRequest(
                "Bug title", "A detailed bug description", FeedbackType.BUG);
        when(feedbackService.createFeedback(eq("proj-pub"), any(CreateFeedbackRequest.class), any(User.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(post("/api/v1/projects/proj-pub/feedbacks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.publicId").value("fb-pub"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.projectPublicId").value("proj-pub"));

        verify(feedbackService).createFeedback(eq("proj-pub"), eq(req), eq(currentUser));
    }

    @Test
    @DisplayName("POST /projects/{id}/feedbacks should return 400 on validation")
    void createFeedbackShouldReturn400OnValidation() throws Exception {
        authenticate();
        CreateFeedbackRequest req = new CreateFeedbackRequest("ab", "short", null);

        mockMvc.perform(post("/api/v1/projects/proj-pub/feedbacks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        verifyNoInteractions(feedbackService);
    }

    @Test
    @DisplayName("GET /projects/{id}/feedbacks should return page")
    void getFeedbacksByProjectShouldReturnPage() throws Exception {
        authenticate();
        Pageable pageable = PageRequest.of(0, 10);
        Page<FeedbackResponse> page = new PageImpl<>(List.of(sampleResponse), pageable, 1);
        when(feedbackService.getFeedbacksByProject(eq("proj-pub"), any(Pageable.class), any(User.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/projects/proj-pub/feedbacks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].publicId").value("fb-pub"))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        verify(feedbackService).getFeedbacksByProject(eq("proj-pub"), any(Pageable.class), eq(currentUser));
        verify(feedbackService, never()).getFeedbacksByProjectAndStatus(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /projects/{id}/feedbacks?status=OPEN should call filtered service")
    void getFeedbacksByProjectWithStatusShouldCallFiltered() throws Exception {
        authenticate();
        Pageable pageable = PageRequest.of(0, 10);
        Page<FeedbackResponse> page = new PageImpl<>(List.of(sampleResponse), pageable, 1);
        when(feedbackService.getFeedbacksByProjectAndStatus(
                eq("proj-pub"), eq(FeedbackStatus.OPEN), any(Pageable.class), any(User.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/projects/proj-pub/feedbacks").param("status", "OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].publicId").value("fb-pub"));

        verify(feedbackService).getFeedbacksByProjectAndStatus(
                eq("proj-pub"), eq(FeedbackStatus.OPEN), any(Pageable.class), eq(currentUser));
        verify(feedbackService, never()).getFeedbacksByProject(any(), any(), any());
    }

    @Test
    @DisplayName("GET /feedbacks/{publicId} should return feedback")
    void getFeedbackByPublicIdShouldReturn200() throws Exception {
        authenticate();
        when(feedbackService.getFeedbackByPublicId("fb-pub", currentUser)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/v1/feedbacks/fb-pub"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicId").value("fb-pub"));
    }

    @Test
    @DisplayName("GET /feedbacks/tester/{id} should return page")
    void getFeedbacksByTesterShouldReturnPage() throws Exception {
        authenticate();
        Pageable pageable = PageRequest.of(0, 10);
        Page<FeedbackResponse> page = new PageImpl<>(List.of(sampleResponse), pageable, 1);
        when(feedbackService.getFeedbacksByTester(eq("tester-pub"), any(Pageable.class), any(User.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/feedbacks/tester/tester-pub"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    @DisplayName("PATCH /feedbacks/{publicId}/status should return updated feedback")
    void updateFeedbackStatusShouldReturn200() throws Exception {
        authenticate();
        UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(FeedbackStatus.IN_PROGRESS, null);
        FeedbackResponse inProgress = new FeedbackResponse(
                "fb-pub", "Bug title", "A detailed bug description",
                FeedbackType.BUG, FeedbackStatus.IN_PROGRESS,
                "proj-pub", "My Project",
                new UserPublicResponse("tester-pub", "Tester", Role.USER, 0),
                LocalDateTime.of(2024, 1, 15, 10, 30),
                null, 0L, false);
        when(feedbackService.updateFeedbackStatus(eq("fb-pub"), any(UpdateFeedbackStatusRequest.class), any(User.class)))
                .thenReturn(inProgress);

        mockMvc.perform(patch("/api/v1/feedbacks/fb-pub/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        verify(feedbackService).updateFeedbackStatus(eq("fb-pub"), eq(req), eq(currentUser));
    }

    @Test
    @DisplayName("PATCH /feedbacks/{publicId}/status should return 400 when status is null")
    void updateFeedbackStatusShouldReturn400WhenStatusNull() throws Exception {
        authenticate();
        UpdateFeedbackStatusRequest req = new UpdateFeedbackStatusRequest(null, null);

        mockMvc.perform(patch("/api/v1/feedbacks/fb-pub/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(feedbackService);
    }

    @Test
    @DisplayName("DELETE /feedbacks/{publicId} should return 204")
    void deleteFeedbackShouldReturn204() throws Exception {
        authenticate();
        doNothing().when(feedbackService).deleteFeedback("fb-pub", currentUser);

        mockMvc.perform(delete("/api/v1/feedbacks/fb-pub"))
                .andExpect(status().isNoContent());

        verify(feedbackService).deleteFeedback("fb-pub", currentUser);
    }

    @Test
    @DisplayName("POST /feedbacks/{publicId}/vote should return VoteResponse")
    void toggleVoteShouldReturn200() throws Exception {
        authenticate();
        VoteResponse voteResponse = new VoteResponse("fb-pub", true, 1L);
        when(feedbackService.toggleVote("fb-pub", currentUser)).thenReturn(voteResponse);

        mockMvc.perform(post("/api/v1/feedbacks/fb-pub/vote"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feedbackPublicId").value("fb-pub"))
                .andExpect(jsonPath("$.voted").value(true))
                .andExpect(jsonPath("$.votesCount").value(1));

        verify(feedbackService).toggleVote("fb-pub", currentUser);
    }
}