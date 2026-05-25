package com.company.project.repository;

import com.company.project.domain.IntegrationType;
import com.company.project.domain.ProjectIntegration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectIntegrationRepository extends JpaRepository<ProjectIntegration, UUID> {
    List<ProjectIntegration> findByProjectId(UUID projectId);
    Optional<ProjectIntegration> findByProjectIdAndType(UUID projectId, IntegrationType type);
}