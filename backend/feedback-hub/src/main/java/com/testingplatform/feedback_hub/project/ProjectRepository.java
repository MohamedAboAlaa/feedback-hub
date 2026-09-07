package com.testingplatform.feedback_hub.project;

import com.testingplatform.feedback_hub.project.domain.Project;
import com.testingplatform.feedback_hub.project.domain.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    @EntityGraph(attributePaths = {"developer"})
    Optional<Project> findByPublicId(String publicId);

    @EntityGraph(attributePaths = {"developer"})
    Page<Project> findByStatus(ProjectStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"developer"})
    Page<Project> findByDeveloperPublicId(String developerPublicId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"developer"})
    Page<Project> findAll(Pageable pageable);

    boolean existsByPublicIdAndDeveloperId(String publicId, Long developerId);

    void deleteByPublicId(String publicId);
}
