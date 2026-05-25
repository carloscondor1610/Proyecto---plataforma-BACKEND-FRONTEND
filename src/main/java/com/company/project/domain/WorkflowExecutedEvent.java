package com.company.project.domain;

import java.time.Instant;
import java.util.UUID;

public record WorkflowExecutedEvent(
        UUID workflowId,
        UUID executionId,
        String status,
        Instant occurredAt
) {
    public WorkflowExecutedEvent {
        if (status == null || status.isBlank()) {
            status = "UNKNOWN";
        }
    }
}