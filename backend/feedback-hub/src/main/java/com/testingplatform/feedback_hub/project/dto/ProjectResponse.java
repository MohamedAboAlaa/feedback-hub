package com.testingplatform.feedback_hub.project.dto;

import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import com.testingplatform.feedback_hub.user.dto.UserPublicResponse;

import java.time.LocalDateTime;

public record ProjectResponse(
        String publicId,
        String title,
        String description,
        String liveUrl,
        ProjectStatus status,
        UserPublicResponse developer,
        LocalDateTime createdAt
) {
    public static ProjectResponse fromEntity(Project project) {
        return new ProjectResponse(
                project.getPublicId(),
                project.getTitle(),
                project.getDescription(),
                project.getLiveUrl(),
                project.getStatus(),
                UserPublicResponse.fromEntity(project.getDeveloper()),
                project.getCreatedAt()
        );
    }
}