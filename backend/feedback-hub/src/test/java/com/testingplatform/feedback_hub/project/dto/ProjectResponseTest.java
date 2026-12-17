package com.testingplatform.feedback_hub.project.dto;

import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ProjectResponse DTO Unit Tests")
class ProjectResponseTest {

    @Test
    @DisplayName("fromEntity should map all fields including nested developer")
    void fromEntityShouldMapAllFields() {
        LocalDateTime created = LocalDateTime.of(2024, 1, 15, 10, 30);

        User dev = User.builder()
                .email("dev@example.com")
                .password("pwd")
                .fullName("Dev User")
                .role(Role.USER)
                .points(15)
                .build();
        dev.setPublicId("dev-pub");

        Project project = Project.builder()
                .title("My Project")
                .description("A detailed description of the project")
                .liveUrl("https://example.com")
                .status(ProjectStatus.ACTIVE)
                .developer(dev)
                .build();
        project.setPublicId("proj-pub");
        project.setCreatedAt(created);

        ProjectResponse response = ProjectResponse.fromEntity(project);

        assertThat(response.publicId()).isEqualTo("proj-pub");
        assertThat(response.title()).isEqualTo("My Project");
        assertThat(response.description()).isEqualTo("A detailed description of the project");
        assertThat(response.liveUrl()).isEqualTo("https://example.com");
        assertThat(response.status()).isEqualTo(ProjectStatus.ACTIVE);
        assertThat(response.createdAt()).isEqualTo(created);

        // Nested developer mapped via UserPublicResponse
        assertThat(response.developer()).isNotNull();
        assertThat(response.developer().publicId()).isEqualTo("dev-pub");
        assertThat(response.developer().fullName()).isEqualTo("Dev User");
        assertThat(response.developer().role()).isEqualTo(Role.USER);
        assertThat(response.developer().points()).isEqualTo(15);
    }
}