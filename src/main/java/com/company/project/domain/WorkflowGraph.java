package com.company.project.domain;

import java.util.List;

public record WorkflowGraph(
        List<Node> nodes,
        List<NodeConnection> connections
) {
}