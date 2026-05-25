package com.company.project.service;

import com.company.project.exception.BusinessException;
import com.company.project.domain.WorkflowGraph;
import com.company.project.domain.Node;
import com.company.project.domain.NodeConnection;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class DagValidator {

    public void validateAcyclic(WorkflowGraph graph) {
        Map<UUID, Set<UUID>> adjacency = buildAdjacencyList(graph);

        Set<UUID> visiting = new HashSet<>();
        Set<UUID> visited = new HashSet<>();

        for (UUID nodeId : adjacency.keySet()) {
            if (hasCycle(nodeId, adjacency, visiting, visited)) {
                throw new BusinessException("Workflow graph contains a cycle. DAG validation failed.");
            }
        }
    }

    private Map<UUID, Set<UUID>> buildAdjacencyList(WorkflowGraph graph) {
        Map<UUID, Set<UUID>> adjacency = new HashMap<>();
        for (Node node : graph.nodes()) {
            adjacency.put(node.getId(), new HashSet<>());
        }
        for (NodeConnection connection : graph.connections()) {
            adjacency.get(connection.getSourceNode().getId())
                    .add(connection.getTargetNode().getId());
        }
        return adjacency;
    }

    private boolean hasCycle(UUID nodeId, Map<UUID, Set<UUID>> adjacency, Set<UUID> visiting, Set<UUID> visited) {
        if (visited.contains(nodeId)) return false;
        if (visiting.contains(nodeId)) return true;

        visiting.add(nodeId);
        for (UUID neighbor : adjacency.getOrDefault(nodeId, Set.of())) {
            if (hasCycle(neighbor, adjacency, visiting, visited)) return true;
        }

        visiting.remove(nodeId);
        visited.add(nodeId);
        return false;
    }
}