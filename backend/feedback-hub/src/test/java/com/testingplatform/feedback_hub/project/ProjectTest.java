package com.testingplatform.feedback_hub.project;

import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Project Entity Unit Tests")
class ProjectTest {

    private User developer() {
        User u = User.builder()
                .email("dev@example.com")
                .password("pwd")
                .fullName("Dev User")
                .role(Role.USER)
                .points(0)
                .build();
        u.setId(1L);
        return u;
    }

    @Test
    @DisplayName("builder should populate all fields")
    void builderShouldPopulateFields() {
        User dev = developer();

        Project project = Project.builder()
                .title("My Project")
                .description("A detailed description of the project")
                .liveUrl("https://example.com")
                .status(ProjectStatus.ACTIVE)
                .developer(dev)
                .build();

        assertThat(project.getTitle()).isEqualTo("My Project");
        assertThat(project.getDescription()).isEqualTo("A detailed description of the project");
        assertThat(project.getLiveUrl()).isEqualTo("https://example.com");
        assertThat(project.getStatus()).isEqualTo(ProjectStatus.ACTIVE);
        assertThat(project.getDeveloper()).isSameAs(dev);
    }

    @Test
    @DisplayName("no-args constructor should leave fields null")
    void noArgsConstructorShouldLeaveFieldsNull() {
        Project project = new Project();

        assertThat(project.getTitle()).isNull();
        assertThat(project.getDescription()).isNull();
        assertThat(project.getLiveUrl()).isNull();
        assertThat(project.getStatus()).isNull();
        assertThat(project.getDeveloper()).isNull();
    }

    @Test
    @DisplayName("setters should work")
    void settersShouldWork() {
        Project project = new Project();
        User dev = developer();

        project.setTitle("T");
        project.setDescription("D");
        project.setLiveUrl("https://x.com");
        project.setStatus(ProjectStatus.COMPLETED);
        project.setDeveloper(dev);

        assertThat(project.getTitle()).isEqualTo("T");
        assertThat(project.getDescription()).isEqualTo("D");
        assertThat(project.getLiveUrl()).isEqualTo("https://x.com");
        assertThat(project.getStatus()).isEqualTo(ProjectStatus.COMPLETED);
        assertThat(project.getDeveloper()).isSameAs(dev);
    }

    @Test
    @DisplayName("ProjectStatus enum should have expected values")
    void projectStatusShouldHaveExpectedValues() {
        assertThat(ProjectStatus.values())
                .containsExactly(ProjectStatus.ACTIVE, ProjectStatus.COMPLETED, ProjectStatus.ARCHIVED);
    }
}