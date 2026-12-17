package com.testingplatform.feedback_hub.project;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testingplatform.feedback_hub.BaseIntegrationTest;
import com.testingplatform.feedback_hub.auth.dto.AuthResponse;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@DisplayName("Project Integration Tests")
class ProjectIntegrationTest extends BaseIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String registerAndGetToken(String emailPrefix) throws Exception {
        String email = emailPrefix + "-" + UUID.randomUUID() + "@example.com";
        UserRegisterRequest req = new UserRegisterRequest(email, "password123", "Test User");
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), AuthResponse.class).accessToken();
    }

    @Test
    @DisplayName("create project -> get -> update -> change status")
    void projectLifecycle() throws Exception {
        String token = registerAndGetToken("dev");

        // Create
        CreateProjectRequest createReq = new CreateProjectRequest(
                "My Project", "A detailed description here", "https://example.com");
        MvcResult createResult = mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("My Project"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();

        ProjectResponse created = objectMapper.readValue(
                createResult.getResponse().getContentAsString(), ProjectResponse.class);
        String publicId = created.publicId();

        // Get
        mockMvc.perform(get("/api/v1/projects/" + publicId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicId").value(publicId));

        // Update
        CreateProjectRequest updateReq = new CreateProjectRequest(
                "Updated Project", "Updated description that is long enough", "https://updated.com");
        mockMvc.perform(put("/api/v1/projects/" + publicId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Project"));

        // Change status
        mockMvc.perform(patch("/api/v1/projects/" + publicId + "/status")
                        .header("Authorization", "Bearer " + token)
                        .param("status", "COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @DisplayName("non-owner cannot update project")
    void nonOwnerCannotUpdate() throws Exception {
        String ownerToken = registerAndGetToken("owner");
        String otherToken = registerAndGetToken("other");

        CreateProjectRequest createReq = new CreateProjectRequest(
                "Owner Project", "A detailed description here", "https://example.com");
        MvcResult result = mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andReturn();
        ProjectResponse created = objectMapper.readValue(
                result.getResponse().getContentAsString(), ProjectResponse.class);

        CreateProjectRequest updateReq = new CreateProjectRequest(
                "Hacked", "Hacked description that is long enough", "https://hacked.com");
        mockMvc.perform(put("/api/v1/projects/" + created.publicId())
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isForbidden());
    }
}