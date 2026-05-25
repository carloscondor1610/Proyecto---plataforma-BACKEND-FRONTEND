package com.company.project.service;

import com.company.project.domain.*;
import com.company.project.dto.MvpDtos.*;
import com.company.project.exception.BusinessException;
import com.company.project.exception.ResourceNotFoundException;
import com.company.project.repository.*;
import com.company.project.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExecutionMvpService {

    private final ProjectAccessService accessService;
    private final WorkflowRepository workflowRepository;
    private final WorkflowExecutionRepository executionRepository;
    private final NodeExecutionResultRepository resultRepository;
    private final NodeRepository nodeRepository;
    private final NodeConnectionRepository edgeRepository;
    private final FlowMvpService flowService;
    private final CopilotClient copilotClient;
    private final DagValidator dagValidator;



    @Transactional(readOnly = true)
    public ListResponse<ExecutionResponse> list(UUID projectId, AuthenticatedUser user) {
        accessService.requireProject(projectId, user);
        return new ListResponse<>(executionRepository.findByWorkflowProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(this::toExecutionResponse)
                .toList(), null);
    }

    @Transactional(readOnly = true)
    public ExecutionDetailResponse detail(UUID projectId, UUID executionId, AuthenticatedUser user) {
        accessService.requireProject(projectId, user);
        WorkflowExecution execution = executionRepository.findById(executionId)
                .filter(ex -> ex.getWorkflow() != null && ex.getWorkflow().getProject() != null)
                .filter(ex -> projectId.equals(ex.getWorkflow().getProject().getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Execution not found"));

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("input", execution.getInputContext() == null ? Map.of() : execution.getInputContext());
        metrics.put("output", execution.getOutputContext() == null ? Map.of() : execution.getOutputContext());
        metrics.put("durationMs", duration(execution.getStartedAt(), execution.getCompletedAt()));

        return new ExecutionDetailResponse(
                execution.getId(),
                projectId,
                execution.getWorkflow().getId(),
                status(execution.getStatus()),
                "SIMULATION",
                metrics,
                execution.getStartedAt(),
                execution.getCompletedAt()
        );
    }

    @Transactional(readOnly = true)
    public ListResponse<StepResponse> steps(UUID projectId, UUID executionId, AuthenticatedUser user) {
        detail(projectId, executionId, user);
        return new ListResponse<>(resultRepository.findByExecutionIdOrderByStartedAtAsc(executionId).stream()
                .map(this::toStepResponse)
                .toList(), null);
    }

    @Transactional(readOnly = true)
    public SseEmitter events(UUID projectId, UUID executionId, AuthenticatedUser user) {
        ExecutionDetailResponse detail = detail(projectId, executionId, user);
        SseEmitter emitter = new SseEmitter(30_000L);
        try {
            emitter.send(SseEmitter.event()
                    .name("execution-status")
                    .data(Map.of(
                            "executionId", detail.id(),
                            "status", detail.status(),
                            "flowId", detail.flowId())));
            emitter.complete();
        } catch (IOException ex) {
            emitter.completeWithError(ex);
        }
        return emitter;
    }

    @Transactional
    public SimulateResponse simulate(UUID projectId, UUID flowId, AuthenticatedUser user, SimulateRequest request) {
        accessService.requireProject(projectId, user);
        Workflow flow = workflowRepository.findByIdAndProjectIdAndDeletedFalse(flowId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Flow not found"));

        dagValidator.validateAcyclic(new WorkflowGraph(nodeRepository.findByWorkflowId(flowId), edgeRepository.findByWorkflowId(flowId)));

        Instant start = Instant.now();
        WorkflowExecution ex = executionRepository.save(WorkflowExecution.builder()
                .workflow(flow)
                .status(ExecutionStatus.RUNNING)
                .inputContext(request.input() == null ? Map.of() : request.input())
                .startedAt(start)
                .build());

        Map<String, Object> context = new LinkedHashMap<>(ex.getInputContext());
        List<Node> orderedNodes = calculateTopologicalOrder(flowId);

        try {
            for (Node node : orderedNodes) {
                Instant nodeStart = Instant.now();
                try {
                    Map<String, Object> output = executeNode(node, context);
                    resultRepository.save(NodeExecutionResult.builder()
                            .execution(ex)
                            .node(node)
                            .status(ExecutionStatus.COMPLETED)
                            .attemptNumber(1)
                            .inputData(new LinkedHashMap<>(context))
                            .outputData(output)
                            .startedAt(nodeStart)
                            .completedAt(Instant.now())
                            .build());
                    context.putAll(output);
                } catch (Exception e) {
                    resultRepository.save(NodeExecutionResult.builder()
                            .execution(ex)
                            .node(node)
                            .status(ExecutionStatus.FAILED)
                            .attemptNumber(1)
                            .inputData(new LinkedHashMap<>(context))
                            .outputData(Map.of("error", e.getMessage()))
                            .startedAt(nodeStart)
                            .completedAt(Instant.now())
                            .build());
                    throw new BusinessException("Execution failed at node: " + node.getId());
                }
            }
            ex.setStatus(ExecutionStatus.COMPLETED);
        } catch (Exception e) {
            ex.setStatus(ExecutionStatus.FAILED);
            throw e;
        } finally {
            ex.setCompletedAt(Instant.now());
            ex.setOutputContext(context);
            executionRepository.save(ex);
        }
        return new SimulateResponse(ex.getId(), "SIMULATION", "SUCCESS", start);
    }



    private ExecutionResponse toExecutionResponse(WorkflowExecution execution) {
        return new ExecutionResponse(
                execution.getId(),
                execution.getWorkflow().getProject().getId(),
                execution.getWorkflow().getId(),
                status(execution.getStatus()),
                "SIMULATION",
                duration(execution.getStartedAt(), execution.getCompletedAt()),
                execution.getStartedAt(),
                execution.getCompletedAt()
        );
    }

    private StepResponse toStepResponse(NodeExecutionResult result) {
        return new StepResponse(
                result.getId(),
                result.getNode().getId().toString(),
                result.getNode().getType().name(),
                status(result.getStatus()),
                duration(result.getStartedAt(), result.getCompletedAt()),
                result.getOutputData() == null ? Map.of() : result.getOutputData()
        );
    }

    private String status(ExecutionStatus status) {
        if (status == null) return "UNKNOWN";
        return switch (status) {
            case COMPLETED -> "SUCCESS";
            case PENDING -> "QUEUED";
            default -> status.name();
        };
    }

    private Long duration(Instant start, Instant end) {
        return start != null && end != null ? end.toEpochMilli() - start.toEpochMilli() : null;
    }

    private List<Node> calculateTopologicalOrder(UUID flowId) {
        List<Node> nodes = nodeRepository.findByWorkflowId(flowId);
        List<NodeConnection> edges = edgeRepository.findByWorkflowId(flowId);

        Map<UUID, List<UUID>> adj = new HashMap<>();
        Map<UUID, Integer> inDegree = new HashMap<>();
        nodes.forEach(n -> {
            adj.put(n.getId(), new ArrayList<>());
            inDegree.put(n.getId(), 0);
        });

        for (NodeConnection edge : edges) {
            adj.get(edge.getSourceNode().getId()).add(edge.getTargetNode().getId());
            inDegree.put(edge.getTargetNode().getId(), inDegree.get(edge.getTargetNode().getId()) + 1);
        }

        Queue<UUID> queue = new LinkedList<>();
        inDegree.forEach((id, count) -> { if (count == 0) queue.add(id); });

        List<Node> sorted = new ArrayList<>();
        Map<UUID, Node> nodeMap = nodes.stream().collect(Collectors.toMap(Node::getId, n -> n));

        while (!queue.isEmpty()) {
            UUID u = queue.poll();
            sorted.add(nodeMap.get(u));
            for (UUID v : adj.get(u)) {
                inDegree.put(v, inDegree.get(v) - 1);
                if (inDegree.get(v) == 0) queue.add(v);
            }
        }
        return sorted;
    }

    private Map<String, Object> executeNode(Node n, Map<String, Object> ctx) {
        return switch (n.getType()) {
            case START -> Map.of("started", true);
            case INPUT -> Map.of("message", String.valueOf(ctx.getOrDefault("message", ctx.getOrDefault("input", "Hola"))));
            case AI -> Map.of("text", copilotClient.generateProductAssistantResponse(ctx));
            case OUTPUT -> Map.of("result", ctx.getOrDefault("text", ctx.getOrDefault("message", "OK")));
            default -> Map.of("status", "SKIPPED");
        };
    }
}