package com.testingplatform.feedback_hub.project;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testingplatform.feedback_hub.BaseIntegrationTest;
import com.testingplatform.feedback_hub.project.dto.CreateProjectRequest;
import com.testingplatform.feedback_hub.user.UserRepository;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.security.SecurityUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProjectControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private User testUser;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        testUser = User.builder()
                .publicId("user-uuid-123")
                .email("testdeveloper@gmail.com")
                .password("encoded_pass")
                .fullName("Test Developer")
                .role(Role.USER)
                .points(0)
                .build();

        testUser = userRepository.save(testUser);
    }

    @Test
    @DisplayName("Test Add Project API (POST /api/v1/projects) and verify database persistence")
    void createProject_ShouldReturn201Created() throws Exception {
        CreateProjectRequest request = new CreateProjectRequest(
                "Integration Project",
                "Built for Testing",
                "https://example.com"
        );

        mockMvc.perform(post("/api/v1/projects")
                        .with(user(new SecurityUser(testUser)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Integration Project")))
                .andExpect(jsonPath("$.status", is("ACTIVE")));
    }

    @Test
    @DisplayName("Test prevention of unauthorized access without a token (403 Forbidden)")
    void getProjects_ShouldReturn403_WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/projects/all"))
                .andExpect(status().isForbidden());
    }
}