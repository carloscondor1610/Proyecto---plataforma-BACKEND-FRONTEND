package com.company.project.repository;

import com.company.project.domain.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkflowRepository extends JpaRepository<Workflow, UUID> {
    List<Workflow> findByProjectIdAndDeletedFalseOrderByUpdatedAtDesc(UUID projectId);
    Optional<Workflow> findByIdAndProjectIdAndDeletedFalse(UUID id, UUID projectId);
    long countByProjectIdAndDeletedFalse(UUID projectId);
}