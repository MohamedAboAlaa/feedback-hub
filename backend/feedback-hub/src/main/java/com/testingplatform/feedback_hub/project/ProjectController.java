package com.testingplatform.feedback_hub.project;

import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import com.testingplatform.feedback_hub.project.dto.CreateProjectRequest;
import com.testingplatform.feedback_hub.project.dto.ProjectResponse;
import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.security.SecurityUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
@Tag(name = "Project Management", description = "Endpoints for creating, managing, filtering, and updating developer projects")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        if (currentUser == null || currentUser.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        ProjectResponse response = projectService.createProject(request, currentUser.getUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PageableAsQueryParam
    public ResponseEntity<Page<ProjectResponse>> getActiveProjects(
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(projectService.getActiveProjects(pageable));
    }

    @GetMapping("/all")
    @PageableAsQueryParam
    public ResponseEntity<Page<ProjectResponse>> getAllProjects(
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        if (currentUser == null || currentUser.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(projectService.getAllProjects(pageable, currentUser.getUser()));
    }

    @GetMapping("/{publicId}")
    public ResponseEntity<ProjectResponse> getProjectByPublicId(@PathVariable String publicId) {
        return ResponseEntity.ok(projectService.getProjectByPublicId(publicId));
    }

    @GetMapping("/developer/{developerPublicId}")
    @PageableAsQueryParam
    public ResponseEntity<Page<ProjectResponse>> getProjectsByDeveloper(
            @PathVariable String developerPublicId,
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(projectService.getProjectsByDeveloper(developerPublicId, pageable));
    }

    @PutMapping("/{publicId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable String publicId,
            @Valid @RequestBody CreateProjectRequest request,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        if (currentUser == null || currentUser.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(projectService.updateProject(publicId, request, currentUser.getUser()));
    }

    @PatchMapping("/{publicId}/status")
    public ResponseEntity<ProjectResponse> updateProjectStatus(
            @PathVariable String publicId,
            @RequestParam ProjectStatus status,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        if (currentUser == null || currentUser.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(projectService.updateProjectStatus(publicId, status, currentUser.getUser()));
    }
}