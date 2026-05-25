package com.company.project.domain;

import java.time.Instant;
import java.util.UUID;

public record ExecutionCompletedEvent(
        UUID workflowId,
        UUID executionId,
        Instant occurredAt,
        String status
) {
    public ExecutionCompletedEvent {
        if (status == null || status.isBlank()) {
            status = "UNKNOWN";
        }
    }
}