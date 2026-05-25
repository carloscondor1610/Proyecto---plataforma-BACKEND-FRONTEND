package com.company.project.service;

import com.company.project.exception.BusinessException;
import com.company.project.domain.WorkflowGraph;
import com.company.project.domain.Node;
import com.company.project.domain.NodeConnection;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;

@Component
public class TopologicalSorter {

    public List<Node> sort(WorkflowGraph graph) {
        Map<UUID, Node> nodesById = new HashMap<>();
        Map<UUID, Integer> indegree = new HashMap<>();
        Map<UUID, List<UUID>> adjacency = new HashMap<>();

        for (Node node : graph.nodes()) {
            nodesById.put(node.getId(), node);
            indegree.put(node.getId(), 0);
            adjacency.put(node.getId(), new ArrayList<>());
        }

        for (NodeConnection connection : graph.connections()) {
            UUID source = connection.getSourceNode().getId();
            UUID target = connection.getTargetNode().getId();
            adjacency.get(source).add(target);
            indegree.put(target, indegree.get(target) + 1);
        }

        Queue<UUID> queue = new ArrayDeque<>();
        indegree.forEach((id, degree) -> {
            if (degree == 0) queue.add(id);
        });

        List<Node> ordered = new ArrayList<>();
        while (!queue.isEmpty()) {
            UUID current = queue.poll();
            ordered.add(nodesById.get(current));
            for (UUID next : adjacency.get(current)) {
                int newDegree = indegree.get(next) - 1;
                indegree.put(next, newDegree);
                if (newDegree == 0) queue.add(next);
            }
        }

        if (ordered.size() != graph.nodes().size()) {
            throw new BusinessException("Workflow graph cannot be topologically sorted because it contains a cycle.");
        }
        return ordered;
    }
}