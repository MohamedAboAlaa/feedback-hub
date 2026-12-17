package com.testingplatform.feedback_hub.project;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testingplatform.feedback_hub.common.exception.ResourceNotFoundException;
import com.testingplatform.feedback_hub.common.security.JwtUtils;
import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import com.testingplatform.feedback_hub.project.dto.CreateProjectRequest;
import com.testingplatform.feedback_hub.project.dto.ProjectResponse;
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

@WebMvcTest(controllers = ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("ProjectController Web MVC Tests")
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private User currentUserEntity;
    private SecurityUser currentSecurityUser;
    private ProjectResponse sampleResponse;
    private UserPublicResponse developerInfo;

    @BeforeEach
    void setUp() {
        currentUserEntity = User.builder()
                .email("owner@example.com")
                .password("pwd")
                .fullName("Owner")
                .role(Role.USER)
                .points(0)
                .build();
        currentUserEntity.setId(1L);
        currentUserEntity.setPublicId("owner-pub");
        currentSecurityUser = new SecurityUser(currentUserEntity);

        developerInfo = new UserPublicResponse("owner-pub", "Owner", Role.USER, 0);
        sampleResponse = new ProjectResponse(
                "proj-pub",
                "My Project",
                "A detailed description of the project",
                "https://example.com",
                ProjectStatus.ACTIVE,
                developerInfo,
                LocalDateTime.of(2024, 1, 15, 10, 30)
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        currentSecurityUser, null, currentSecurityUser.getAuthorities()));
    }

    @Test
    @DisplayName("POST / should create project and return 201")
    void createProjectShouldReturn201() throws Exception {
        authenticate();
        CreateProjectRequest req = new CreateProjectRequest(
                "New Project", "A detailed description here", "https://example.com");
        when(projectService.createProject(any(CreateProjectRequest.class), any(User.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.publicId").value("proj-pub"))
                .andExpect(jsonPath("$.title").value("My Project"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.developer.publicId").value("owner-pub"));

        verify(projectService).createProject(eq(req), eq(currentUserEntity));
    }

    @Test
    @DisplayName("POST / should return 400 on validation failure")
    void createProjectShouldReturn400OnValidation() throws Exception {
        authenticate();
        CreateProjectRequest req = new CreateProjectRequest("ab", "short", "not-a-url");

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data.title").exists())
                .andExpect(jsonPath("$.data.description").exists())
                .andExpect(jsonPath("$.data.liveUrl").exists());

        verifyNoInteractions(projectService);
    }

    @Test
    @DisplayName("GET / should return page of active projects")
    void getActiveProjectsShouldReturnPage() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<ProjectResponse> page = new PageImpl<>(List.of(sampleResponse), pageable, 1);
        when(projectService.getActiveProjects(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/projects")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].publicId").value("proj-pub"))
                .andExpect(jsonPath("$.content[0].title").value("My Project"))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        verify(projectService).getActiveProjects(any(Pageable.class));
    }

    @Test
    @DisplayName("GET /all should return all projects for admin")
    void getAllProjectsShouldReturnPage() throws Exception {
        authenticate();
        Pageable pageable = PageRequest.of(0, 10);
        Page<ProjectResponse> page = new PageImpl<>(List.of(sampleResponse), pageable, 1);
        when(projectService.getAllProjects(any(Pageable.class), any(User.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/projects/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].publicId").value("proj-pub"))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        verify(projectService).getAllProjects(any(Pageable.class), eq(currentUserEntity));
    }

    @Test
    @DisplayName("GET /all should return 403 when service throws AccessDeniedException")
    void getAllProjectsShouldReturn403ForNonAdmin() throws Exception {
        authenticate();
        when(projectService.getAllProjects(any(Pageable.class), any(User.class)))
                .thenThrow(new org.springframework.security.access.AccessDeniedException(
                        "You are not authorized to see that"));

        mockMvc.perform(get("/api/v1/projects/all"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /{publicId} should return project")
    void getProjectByPublicIdShouldReturn200() throws Exception {
        when(projectService.getProjectByPublicId("proj-pub")).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/v1/projects/proj-pub"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicId").value("proj-pub"))
                .andExpect(jsonPath("$.title").value("My Project"));

        verify(projectService).getProjectByPublicId("proj-pub");
    }

    @Test
    @DisplayName("GET /{publicId} should return 404 when not found")
    void getProjectByPublicIdShouldReturn404() throws Exception {
        when(projectService.getProjectByPublicId("missing"))
                .thenThrow(new ResourceNotFoundException("Project not found with id: missing"));

        mockMvc.perform(get("/api/v1/projects/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("GET /developer/{id} should return developer projects page")
    void getProjectsByDeveloperShouldReturnPage() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<ProjectResponse> page = new PageImpl<>(List.of(sampleResponse), pageable, 1);
        when(projectService.getProjectsByDeveloper(eq("owner-pub"), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/projects/developer/owner-pub"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].developer.publicId").value("owner-pub"));

        verify(projectService).getProjectsByDeveloper(eq("owner-pub"), any(Pageable.class));
    }

    @Test
    @DisplayName("PUT /{publicId} should update project")
    void updateProjectShouldReturn200() throws Exception {
        authenticate();
        CreateProjectRequest req = new CreateProjectRequest(
                "Updated Title", "Updated description that is long enough", "https://updated.com");
        when(projectService.updateProject(eq("proj-pub"), any(CreateProjectRequest.class), any(User.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(put("/api/v1/projects/proj-pub")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicId").value("proj-pub"));

        verify(projectService).updateProject(eq("proj-pub"), eq(req), eq(currentUserEntity));
    }

    @Test
    @DisplayName("PUT /{publicId} should return 400 on validation failure")
    void updateProjectShouldReturn400OnValidation() throws Exception {
        authenticate();
        CreateProjectRequest req = new CreateProjectRequest("", "short", "bad");

        mockMvc.perform(put("/api/v1/projects/proj-pub")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        verifyNoInteractions(projectService);
    }

    @Test
    @DisplayName("PUT /{publicId} should return 403 when not owner")
    void updateProjectShouldReturn403() throws Exception {
        authenticate();
        CreateProjectRequest req = new CreateProjectRequest(
                "Updated Title", "Updated description that is long enough", "https://updated.com");
        when(projectService.updateProject(eq("proj-pub"), any(CreateProjectRequest.class), any(User.class)))
                .thenThrow(new org.springframework.security.access.AccessDeniedException(
                        "You are not authorized to modify or delete this project"));

        mockMvc.perform(put("/api/v1/projects/proj-pub")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PATCH /{publicId}/status should update status")
    void updateProjectStatusShouldReturn200() throws Exception {
        authenticate();
        ProjectResponse completed = new ProjectResponse(
                "proj-pub", "My Project", "A detailed description of the project",
                "https://example.com", ProjectStatus.COMPLETED, developerInfo,
                LocalDateTime.of(2024, 1, 15, 10, 30));
        when(projectService.updateProjectStatus(eq("proj-pub"), eq(ProjectStatus.COMPLETED), any(User.class)))
                .thenReturn(completed);

        mockMvc.perform(patch("/api/v1/projects/proj-pub/status")
                        .param("status", "COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        verify(projectService).updateProjectStatus(eq("proj-pub"), eq(ProjectStatus.COMPLETED), eq(currentUserEntity));
    }

    @Test
    @DisplayName("PATCH /{publicId}/status should return 400 for invalid status enum")
    void updateProjectStatusShouldReturn400ForInvalidEnum() throws Exception {
        authenticate();

        mockMvc.perform(patch("/api/v1/projects/proj-pub/status")
                        .param("status", "INVALID_STATUS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        verifyNoInteractions(projectService);
    }
}