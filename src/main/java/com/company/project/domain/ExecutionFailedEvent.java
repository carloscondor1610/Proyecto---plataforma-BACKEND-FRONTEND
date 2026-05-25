package com.company.project.domain;

import java.time.Instant;
import java.util.UUID;

public record ExecutionFailedEvent(
        UUID workflowId,
        UUID executionId,
        String reason,
        Instant occurredAt
) {
    public ExecutionFailedEvent {
        if (reason == null || reason.isBlank()) {
            reason = "UNKNOWN_ERROR";
        }
    }
}