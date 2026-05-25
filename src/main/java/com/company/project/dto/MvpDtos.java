package com.company.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class MvpDtos {
    private MvpDtos() {}

    public record CreateProjectRequest(
            @NotBlank @Size(max = 140) String name,
            @Size(max = 700) String description
    ) {}

    public record UpdateProjectRequest(
            @Size(max = 140) String name,
            @Size(max = 700) String description
    ) {}

    public record ProjectResponse(
            UUID id,
            String name,
            String description,
            String status,
            long membersCount,
            long flowsCount,
            String lastExecutionStatus,
            Instant lastActivityAt,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record ListResponse<T>(
            List<T> items,
            String nextCursor
    ) {}

    public record CreateFlowRequest(
            @NotBlank @Size(max = 160) String name
    ) {}

    public record SaveFlowRequest(
            @Size(max = 160) String name,
            GraphDto graph
    ) {}

    public record FlowSummaryResponse(
            UUID id,
            String name,
            Instant updatedAt
    ) {}

    public record FlowDetailResponse(
            UUID id,
            String name,
            GraphDto graph,
            Instant updatedAt
    ) {}

    public record GraphDto(
            List<NodeDto> nodes,
            List<EdgeDto> edges,
            Map<String, Object> viewport
    ) {}

    public record NodeDto(
            String id,
            String type,
            PositionDto position,
            Map<String, Object> config
    ) {}

    public record EdgeDto(
            String id,
            String source,
            String target
    ) {}

    public record PositionDto(
            Integer x,
            Integer y
    ) {}

    public record ValidationResponse(
            boolean valid,
            List<ValidationErrorDto> errors
    ) {}

    public record ValidationErrorDto(
            String nodeId,
            String code,
            String message
    ) {}

    public record SimulateRequest(
            Map<String, Object> input
    ) {}

    public record SimulateResponse(
            UUID executionId,
            String mode,
            String status,
            Instant startedAt
    ) {}

    public record ExecutionResponse(
            UUID id,
            UUID projectId,
            UUID flowId,
            String status,
            String mode,
            Long durationMs,
            Instant startedAt,
            Instant endedAt
    ) {}

    public record ExecutionDetailResponse(
            UUID id,
            UUID projectId,
            UUID flowId,
            String status,
            String mode,
            Map<String, Object> metrics,
            Instant startedAt,
            Instant endedAt
    ) {}

    public record StepResponse(
            UUID stepId,
            String nodeId,
            String nodeType,
            String status,
            Long durationMs,
            Map<String, Object> output
    ) {}

    public record GitHubModelKeyRequest(
            @NotBlank String apiKey
    ) {}

    public record IntegrationConfigRequest(
            Map<String, Object> config
    ) {}

    public record IntegrationResponse(
            String type,
            String provider,
            String status,
            Instant lastCheckedAt
    ) {}

    public record GitHubModelTestResponse(
            String provider,
            boolean ok,
            long latencyMs
    ) {}

    public record IntegrationTestResponse(
            String provider,
            boolean ok,
            long latencyMs
    ) {}

    public record HomeResponse(
            Map<String, Long> health,
            List<ProjectResponse> recentProjects,
            List<ExecutionResponse> recentExecutions,
            Map<String, Object> resume
    ) {}
}