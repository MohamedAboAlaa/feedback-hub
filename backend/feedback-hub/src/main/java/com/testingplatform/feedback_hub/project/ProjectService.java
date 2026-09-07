package com.testingplatform.feedback_hub.project;

import com.testingplatform.feedback_hub.common.exception.ResourceNotFoundException;
import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import com.testingplatform.feedback_hub.project.dto.CreateProjectRequest;
import com.testingplatform.feedback_hub.project.dto.ProjectResponse;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;

    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request, User currentUser) {
        Project project = Project.builder()
                .title(request.title())
                .description(request.description())
                .liveUrl(request.liveUrl())
                .status(ProjectStatus.ACTIVE)
                .developer(currentUser)
                .build();

        Project savedProject = projectRepository.save(project);
        return ProjectResponse.fromEntity(savedProject);
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProjectByPublicId(String publicId) {
        Project project = findProjectByPublicIdOrThrow(publicId);
        return ProjectResponse.fromEntity(project);
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> getActiveProjects(Pageable pageable) {
        return projectRepository.findByStatus(ProjectStatus.ACTIVE, pageable)
                .map(ProjectResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> getAllProjects(Pageable pageable, User currentUser) {
        verifyAdmin(currentUser);
        return projectRepository.findAll(pageable)
                .map(ProjectResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> getProjectsByDeveloper(String developerPublicId, Pageable pageable) {
        return projectRepository.findByDeveloperPublicId(developerPublicId, pageable)
                .map(ProjectResponse::fromEntity);
    }

    @Transactional
    public ProjectResponse updateProject(String publicId, CreateProjectRequest request, User currentUser) {
        Project project = findProjectByPublicIdOrThrow(publicId);

        verifyOwnership(project, currentUser);

        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setLiveUrl(request.liveUrl());

        return ProjectResponse.fromEntity(project);
    }

    @Transactional
    public ProjectResponse updateProjectStatus(String publicId, ProjectStatus newStatus, User currentUser) {
        Project project = findProjectByPublicIdOrThrow(publicId);

        verifyOwnership(project, currentUser);

        project.setStatus(newStatus);
        return ProjectResponse.fromEntity(project);
    }

    @Transactional
    public void deleteProject(String publicId, User currentUser) {
        Project project = findProjectByPublicIdOrThrow(publicId);

        verifyOwnership(project, currentUser);

        projectRepository.delete(project);
    }

    // --- Helper Methods ---

    private Project findProjectByPublicIdOrThrow(String publicId) {
        return projectRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + publicId));
    }

    private void verifyOwnership(Project project, User currentUser) {
        boolean isOwner = project.getDeveloper().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You are not authorized to modify or delete this project");
        }
    }

    private void verifyAdmin(User currentUser) {
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isAdmin) {
            throw new AccessDeniedException("You are not authorized to see that");
        }
    }
}