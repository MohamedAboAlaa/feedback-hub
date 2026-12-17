package com.testingplatform.feedback_hub.feedback;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testingplatform.feedback_hub.BaseIntegrationTest;
import com.testingplatform.feedback_hub.auth.dto.AuthResponse;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackType;
import com.testingplatform.feedback_hub.feedback.dto.CreateFeedbackRequest;
import com.testingplatform.feedback_hub.feedback.dto.FeedbackResponse;
import com.testingplatform.feedback_hub.feedback.dto.UpdateFeedbackStatusRequest;
import com.testingplatform.feedback_hub.project.dto.CreateProjectRequest;
import com.testingplatform.feedback_hub.project.dto.ProjectResponse;
import com.testingplatform.feedback_hub.user.dto.UserRegisterRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@DisplayName("Feedback Integration Tests")
class FeedbackIntegrationTest extends BaseIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String register(String emailPrefix) throws Exception {
        String email = emailPrefix + "-" + UUID.randomUUID() + "@example.com";
        UserRegisterRequest req = new UserRegisterRequest(email, "password123", "Test User");
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), AuthResponse.class).accessToken();
    }

    private String createProject(String token) throws Exception {
        CreateProjectRequest req = new CreateProjectRequest(
                "Test Project", "A detailed description here", "https://example.com");
        MvcResult result = mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), ProjectResponse.class).publicId();
    }

    @Test
    @DisplayName("full feedback flow: create -> vote -> status transitions -> point award")
    void fullFeedbackFlow() throws Exception {
        String devToken = register("dev");
        String testerToken = register("tester");
        String projectId = createProject(devToken);

        // Create feedback
        CreateFeedbackRequest fbReq = new CreateFeedbackRequest(
                "Bug in login", "The login button does nothing when clicked", FeedbackType.BUG);
        MvcResult fbResult = mockMvc.perform(post("/api/v1/projects/" + projectId + "/feedbacks")
                        .header("Authorization", "Bearer " + testerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fbReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andReturn();
        FeedbackResponse fb = objectMapper.readValue(
                fbResult.getResponse().getContentAsString(), FeedbackResponse.class);
        String fbId = fb.publicId();

        // Vote
        mockMvc.perform(post("/api/v1/feedbacks/" + fbId + "/vote")
                        .header("Authorization", "Bearer " + testerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.voted").value(true))
                .andExpect(jsonPath("$.votesCount").value(1));

        // OPEN -> IN_PROGRESS (developer)
        UpdateFeedbackStatusRequest toProgress = new UpdateFeedbackStatusRequest(
                com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus.IN_PROGRESS, null);
        mockMvc.perform(patch("/api/v1/feedbacks/" + fbId + "/status")
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(toProgress)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // IN_PROGRESS -> RESOLVED (awards points)
        UpdateFeedbackStatusRequest toResolved = new UpdateFeedbackStatusRequest(
                com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus.RESOLVED, null);
        mockMvc.perform(patch("/api/v1/feedbacks/" + fbId + "/status")
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(toResolved)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        // Verify tester got 10 points
        MvcResult meResult = mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + testerToken))
                .andExpect(status().isOk())
                .andReturn();
        String meJson = meResult.getResponse().getContentAsString();
        assertThat(meJson).contains("\"points\":10");
    }

    @Test
    @DisplayName("developer cannot submit feedback on own project")
    void developerCannotFeedbackOwnProject() throws Exception {
        String devToken = register("dev2");
        String projectId = createProject(devToken);

        CreateFeedbackRequest fbReq = new CreateFeedbackRequest(
                "Self feedback", "A detailed description here", FeedbackType.GENERAL);
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/feedbacks")
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fbReq)))
                .andExpect(status().isBadRequest());
    }
}