package com.company.project.repository;

import com.company.project.domain.WorkflowExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkflowExecutionRepository extends JpaRepository<WorkflowExecution, UUID> {
    List<WorkflowExecution> findByWorkflowIdOrderByCreatedAtDesc(UUID workflowId);
    List<WorkflowExecution> findByWorkflowProjectIdOrderByCreatedAtDesc(UUID projectId);
}