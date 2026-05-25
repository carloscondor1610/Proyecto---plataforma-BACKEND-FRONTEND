package com.company.project.domain;

import java.time.Instant;
import java.util.UUID;

public record NodeExecutedEvent(
        UUID workflowId,
        UUID executionId,
        UUID nodeId,
        Instant occurredAt
) {
}