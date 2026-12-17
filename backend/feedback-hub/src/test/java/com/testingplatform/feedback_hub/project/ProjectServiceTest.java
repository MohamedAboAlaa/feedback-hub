package com.testingplatform.feedback_hub.project;

import com.testingplatform.feedback_hub.common.exception.ResourceNotFoundException;
import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import com.testingplatform.feedback_hub.project.dto.CreateProjectRequest;
import com.testingplatform.feedback_hub.project.dto.ProjectResponse;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectService Unit Tests")
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectService projectService;

    private User owner;
    private User otherUser;
    private User admin;
    private Project project;

    @BeforeEach
    void setUp() {
        LocalDateTime created = LocalDateTime.of(2024, 1, 15, 10, 30);

        owner = User.builder()
                .email("owner@example.com")
                .password("pwd")
                .fullName("Owner")
                .role(Role.USER)
                .points(0)
                .build();
        owner.setId(1L);
        owner.setPublicId("owner-pub");

        otherUser = User.builder()
                .email("other@example.com")
                .password("pwd")
                .fullName("Other")
                .role(Role.USER)
                .points(0)
                .build();
        otherUser.setId(2L);
        otherUser.setPublicId("other-pub");

        admin = User.builder()
                .email("admin@example.com")
                .password("pwd")
                .fullName("Admin")
                .role(Role.ADMIN)
                .points(0)
                .build();
        admin.setId(3L);
        admin.setPublicId("admin-pub");

        project = Project.builder()
                .title("My Project")
                .description("A detailed description of the project")
                .liveUrl("https://example.com")
                .status(ProjectStatus.ACTIVE)
                .developer(owner)
                .build();
        project.setId(10L);
        project.setPublicId("proj-pub");
        project.setCreatedAt(created);
    }

    private CreateProjectRequest validRequest() {
        return new CreateProjectRequest(
                "Updated Title", "Updated description that is long enough", "https://updated.com");
    }

    @Nested
    @DisplayName("createProject")
    class CreateProject {

        @Test
        @DisplayName("should create project with ACTIVE status and current user as developer")
        void shouldCreateProject() {
            CreateProjectRequest req = validRequest();
            when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
                Project p = inv.getArgument(0);
                p.setId(11L);
                p.setPublicId("new-proj-pub");
                return p;
            });

            ProjectResponse response = projectService.createProject(req, owner);

            ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
            verify(projectRepository).save(captor.capture());
            Project saved = captor.getValue();

            assertThat(saved.getTitle()).isEqualTo("Updated Title");
            assertThat(saved.getDescription()).isEqualTo("Updated description that is long enough");
            assertThat(saved.getLiveUrl()).isEqualTo("https://updated.com");
            assertThat(saved.getStatus()).isEqualTo(ProjectStatus.ACTIVE);
            assertThat(saved.getDeveloper()).isSameAs(owner);

            assertThat(response.publicId()).isEqualTo("new-proj-pub");
            assertThat(response.title()).isEqualTo("Updated Title");
            assertThat(response.developer().publicId()).isEqualTo("owner-pub");
        }
    }

    @Nested
    @DisplayName("getProjectByPublicId")
    class GetProjectByPublicId {

        @Test
        @DisplayName("should return project when found")
        void shouldReturnProject() {
            when(projectRepository.findByPublicId("proj-pub")).thenReturn(Optional.of(project));

            ProjectResponse response = projectService.getProjectByPublicId("proj-pub");

            assertThat(response.publicId()).isEqualTo("proj-pub");
            assertThat(response.title()).isEqualTo("My Project");
            assertThat(response.status()).isEqualTo(ProjectStatus.ACTIVE);
        }

        @Test
        @DisplayName("should throw when not found")
        void shouldThrowWhenNotFound() {
            when(projectRepository.findByPublicId("missing")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> projectService.getProjectByPublicId("missing"))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Project not found with id: missing");
        }
    }

    @Nested
    @DisplayName("getActiveProjects")
    class GetActiveProjects {

        @Test
        @DisplayName("should return mapped page of active projects")
        void shouldReturnActiveProjects() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Project> page = new PageImpl<>(List.of(project), pageable, 1);

            when(projectRepository.findByStatus(ProjectStatus.ACTIVE, pageable)).thenReturn(page);

            Page<ProjectResponse> result = projectService.getActiveProjects(pageable);

            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getContent().get(0).publicId()).isEqualTo("proj-pub");
            assertThat(result.getContent().get(0).status()).isEqualTo(ProjectStatus.ACTIVE);
        }

        @Test
        @DisplayName("should return empty page when no active projects")
        void shouldReturnEmptyPage() {
            Pageable pageable = PageRequest.of(0, 10);
            when(projectRepository.findByStatus(ProjectStatus.ACTIVE, pageable))
                    .thenReturn(Page.empty(pageable));

            Page<ProjectResponse> result = projectService.getActiveProjects(pageable);

            assertThat(result.getTotalElements()).isZero();
            assertThat(result.getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("getAllProjects")
    class GetAllProjects {

        @Test
        @DisplayName("should return all projects when called by admin")
        void shouldReturnAllProjectsForAdmin() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Project> page = new PageImpl<>(List.of(project), pageable, 1);
            when(projectRepository.findAll(pageable)).thenReturn(page);

            Page<ProjectResponse> result = projectService.getAllProjects(pageable, admin);

            assertThat(result.getTotalElements()).isEqualTo(1);
            verify(projectRepository).findAll(pageable);
        }

        @Test
        @DisplayName("should throw AccessDeniedException for non-admin")
        void shouldThrowForNonAdmin() {
            Pageable pageable = PageRequest.of(0, 10);

            assertThatThrownBy(() -> projectService.getAllProjects(pageable, owner))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("You are not authorized to see that");

            verify(projectRepository, never()).findAll(any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("getProjectsByDeveloper")
    class GetProjectsByDeveloper {

        @Test
        @DisplayName("should return mapped page for developer")
        void shouldReturnDeveloperProjects() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Project> page = new PageImpl<>(List.of(project), pageable, 1);

            when(projectRepository.findByDeveloperPublicId("owner-pub", pageable)).thenReturn(page);

            Page<ProjectResponse> result = projectService.getProjectsByDeveloper("owner-pub", pageable);

            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getContent().get(0).developer().publicId()).isEqualTo("owner-pub");
        }
    }

    @Nested
    @DisplayName("updateProject")
    class UpdateProject {

        @Test
        @DisplayName("should update fields when owner calls")
        void shouldUpdateWhenOwner() {
            when(projectRepository.findByPublicId("proj-pub")).thenReturn(Optional.of(project));

            ProjectResponse response = projectService.updateProject("proj-pub", validRequest(), owner);

            assertThat(project.getTitle()).isEqualTo("Updated Title");
            assertThat(project.getDescription()).isEqualTo("Updated description that is long enough");
            assertThat(project.getLiveUrl()).isEqualTo("https://updated.com");
            assertThat(response.title()).isEqualTo("Updated Title");
        }

        @Test
        @DisplayName("should allow admin to update any project")
        void shouldAllowAdmin() {
            when(projectRepository.findByPublicId("proj-pub")).thenReturn(Optional.of(project));

            ProjectResponse response = projectService.updateProject("proj-pub", validRequest(), admin);

            assertThat(response.title()).isEqualTo("Updated Title");
        }

        @Test
        @DisplayName("should throw AccessDeniedException when non-owner non-admin")
        void shouldThrowWhenNotOwner() {
            when(projectRepository.findByPublicId("proj-pub")).thenReturn(Optional.of(project));

            assertThatThrownBy(() -> projectService.updateProject("proj-pub", validRequest(), otherUser))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("You are not authorized to modify or delete this project");

            // Ensure project was NOT mutated
            assertThat(project.getTitle()).isEqualTo("My Project");
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when project missing")
        void shouldThrowWhenMissing() {
            when(projectRepository.findByPublicId("missing")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> projectService.updateProject("missing", validRequest(), owner))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("updateProjectStatus")
    class UpdateProjectStatus {

        @Test
        @DisplayName("should update status when owner calls")
        void shouldUpdateStatusWhenOwner() {
            when(projectRepository.findByPublicId("proj-pub")).thenReturn(Optional.of(project));

            ProjectResponse response = projectService.updateProjectStatus(
                    "proj-pub", ProjectStatus.COMPLETED, owner);

            assertThat(project.getStatus()).isEqualTo(ProjectStatus.COMPLETED);
            assertThat(response.status()).isEqualTo(ProjectStatus.COMPLETED);
        }

        @Test
        @DisplayName("should allow admin to update status")
        void shouldAllowAdmin() {
            when(projectRepository.findByPublicId("proj-pub")).thenReturn(Optional.of(project));

            ProjectResponse response = projectService.updateProjectStatus(
                    "proj-pub", ProjectStatus.ARCHIVED, admin);

            assertThat(response.status()).isEqualTo(ProjectStatus.ARCHIVED);
        }

        @Test
        @DisplayName("should throw AccessDeniedException when non-owner non-admin")
        void shouldThrowWhenNotOwner() {
            when(projectRepository.findByPublicId("proj-pub")).thenReturn(Optional.of(project));

            assertThatThrownBy(() -> projectService.updateProjectStatus(
                    "proj-pub", ProjectStatus.ARCHIVED, otherUser))
                    .isInstanceOf(AccessDeniedException.class);

            assertThat(project.getStatus()).isEqualTo(ProjectStatus.ACTIVE);
        }
    }
}