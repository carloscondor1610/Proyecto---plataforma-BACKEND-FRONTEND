package com.company.project.repository;

import com.company.project.domain.Node;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NodeRepository extends JpaRepository<Node, UUID> {
    List<Node> findByWorkflowId(UUID workflowId);
}
