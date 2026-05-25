package com.company.project.repository;

import com.company.project.domain.NodeConnection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NodeConnectionRepository extends JpaRepository<NodeConnection, UUID> {
    List<NodeConnection> findByWorkflowId(UUID workflowId);
}