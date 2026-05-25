package com.company.project.domain;

import java.time.Instant;
import java.util.UUID;

public record WorkflowStartedEvent(
        UUID workflowId,
        UUID executionId,
        Instant occurredAt
) {
}