package com.company.project.repository;

import com.company.project.domain.NodeExecutionResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NodeExecutionResultRepository extends JpaRepository<NodeExecutionResult, UUID> {
    List<NodeExecutionResult> findByExecutionIdOrderByStartedAtAsc(UUID executionId);
}