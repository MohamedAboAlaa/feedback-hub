package com.testingplatform.feedback_hub.project;

import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import com.testingplatform.feedback_hub.project.dto.CreateProjectRequest;
import com.testingplatform.feedback_hub.project.dto.ProjectResponse;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    @DisplayName("Create a new project and assign the current user as its developer")
    void createProject_ShouldCreateProjectSuccessfully() {
        // Arrange
        User developer = User.builder().id(1L).email("dev@example.com").role(Role.USER).build();
        CreateProjectRequest request = new CreateProjectRequest("Title", "Description", "https://live.com");

        Project savedProject = Project.builder()
                .publicId("proj-123")
                .title(request.title())
                .description(request.description())
                .liveUrl(request.liveUrl())
                .status(ProjectStatus.ACTIVE)
                .developer(developer)
                .build();

        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        // Act
        ProjectResponse response = projectService.createProject(request, developer);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.title()).isEqualTo("Title");
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    @DisplayName("Prevent project modification if the user is not the project owner")
    void updateProject_ShouldThrowAccessDeniedException_WhenUserIsNotOwner() {
        // Arrange
        User owner = User.builder().id(1L).role(Role.USER).build();
        User stranger = User.builder().id(2L).role(Role.USER).build();

        Project project = Project.builder()
                .publicId("proj-123")
                .developer(owner)
                .build();

        CreateProjectRequest updateRequest = new CreateProjectRequest("New Title", "New Desc", "https://new.com");

        when(projectRepository.findByPublicId("proj-123")).thenReturn(Optional.of(project));

        // Act & Assert
        assertThatThrownBy(() -> projectService.updateProject("proj-123", updateRequest, stranger))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("You are not authorized");
    }
}