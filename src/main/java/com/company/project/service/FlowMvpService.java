package com.company.project.service;

import com.company.project.exception.BusinessException;
import com.company.project.exception.ResourceNotFoundException;
import com.company.project.dto.MvpDtos.*;
import com.company.project.domain.*;
import com.company.project.repository.*;
import com.company.project.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlowMvpService {
    private final ProjectAccessService accessService;
    private final WorkflowRepository workflowRepository;
    private final NodeRepository nodeRepository;
    private final NodeConnectionRepository connectionRepository;
    private final com.company.project.mapper.WorkflowMapper workflowMapper;
    private final DagValidator dagValidator;

    @Transactional(readOnly = true)
    public ListResponse<FlowSummaryResponse> list(UUID projectId, AuthenticatedUser user) {
        accessService.requireProject(projectId, user);
        return new ListResponse<>(workflowRepository.findByProjectIdAndDeletedFalseOrderByUpdatedAtDesc(projectId).stream().map(workflowMapper::toSummary).toList(), null);
    }

    @Transactional
    public FlowSummaryResponse create(UUID projectId, AuthenticatedUser user, CreateFlowRequest req) {
        Project project = accessService.requireProject(projectId, user);
        Workflow flow = Workflow.builder().project(project).name(req.name().trim()).status(WorkflowStatus.DRAFT).versionNumber(1).build();
        Workflow saved = workflowRepository.save(flow);
        createDefaultGraph(saved);
        return workflowMapper.toSummary(saved);
    }

    @Transactional(readOnly = true)
    public FlowDetailResponse get(UUID projectId, UUID flowId, AuthenticatedUser user) {
        accessService.requireProject(projectId, user);
        Workflow flow = workflowRepository.findByIdAndProjectIdAndDeletedFalse(flowId, projectId).orElseThrow(() -> new ResourceNotFoundException("Flow not found"));
        return workflowMapper.toDetail(flow);
    }

    @Transactional
    public FlowDetailResponse save(UUID projectId, UUID flowId, AuthenticatedUser user, SaveFlowRequest req) {
        accessService.requireProject(projectId, user);
        Workflow flow = workflowRepository.findByIdAndProjectIdAndDeletedFalse(flowId, projectId).orElseThrow(() -> new ResourceNotFoundException("Flow not found"));
        if (req.name()!=null && !req.name().isBlank()) flow.setName(req.name().trim());
        if (req.graph()!=null) replaceGraph(flow, req.graph());
        flow.setVersionNumber((flow.getVersionNumber()==null?1:flow.getVersionNumber())+1);
        return workflowMapper.toDetail(flow);
    }

    @Transactional(readOnly = true)
    public ValidationResponse validate(UUID projectId, UUID flowId, AuthenticatedUser user) {
        FlowDetailResponse detail = get(projectId, flowId, user);
        List<ValidationErrorDto> errors = validateGraph(detail.graph());
        if (errors.isEmpty()) {
            try {
                dagValidator.validateAcyclic(new WorkflowGraph(nodeRepository.findByWorkflowId(flowId), connectionRepository.findByWorkflowId(flowId)));
            } catch (BusinessException e) {
                errors.add(new ValidationErrorDto(null, "CYCLIC_GRAPH", e.getMessage()));
            }
        }
        return new ValidationResponse(errors.isEmpty(), errors);
    }

    public List<ValidationErrorDto> validateGraph(GraphDto graph) {
        List<ValidationErrorDto> errors = new ArrayList<>();
        if (graph == null || graph.nodes()==null || graph.nodes().isEmpty()) return List.of(new ValidationErrorDto(null,"EMPTY_FLOW","El flujo debe tener nodos."));
        Map<String, NodeDto> nodes = graph.nodes().stream().collect(Collectors.toMap(NodeDto::id, Function.identity(), (a,b)->a));
        long starts = graph.nodes().stream().filter(n -> "START".equalsIgnoreCase(n.type())).count();
        if (starts != 1) errors.add(new ValidationErrorDto(null,"INVALID_START","El flujo debe tener exactamente un nodo START."));
        for (NodeDto n: graph.nodes()) {
            if ("AI".equalsIgnoreCase(n.type())) {
                Object prompt = n.config()==null? null : n.config().get("prompt");
                if (prompt == null || prompt.toString().isBlank()) errors.add(new ValidationErrorDto(n.id(),"MISSING_PROMPT","El nodo AI requiere prompt."));
            }
        }
        if (graph.edges()!=null) for (EdgeDto e: graph.edges()) {
            if (!nodes.containsKey(e.source()) || !nodes.containsKey(e.target())) errors.add(new ValidationErrorDto(e.id(),"BROKEN_EDGE","La conexión apunta a un nodo inexistente."));
        }
        return errors;
    }

    private void createDefaultGraph(Workflow flow) {
        Node s = saveNode(flow,"Inicio",NodeType.START,120,80,Map.of());
        Node i = saveNode(flow,"Pregunta Cliente",NodeType.INPUT,280,80,Map.of("label","Pregunta Cliente"));
        Node a = saveNode(flow,"Respuesta IA",NodeType.AI,460,80,Map.of("model","copilot-base","prompt","Responde como asistente de ventas."));
        Node o = saveNode(flow,"Respuesta",NodeType.OUTPUT,640,80,Map.of("label","Respuesta"));
        saveEdge(flow,s,i); saveEdge(flow,i,a); saveEdge(flow,a,o);
    }

    private Node saveNode(Workflow f,String name,NodeType type,int x,int y,Map<String,Object> c){
        return nodeRepository.save(Node.builder().workflow(f).name(name).type(type).positionX(x).positionY(y).configuration(c).enabled(true).build());
    }

    private void saveEdge(Workflow f,Node s,Node t){
        connectionRepository.save(NodeConnection.builder().workflow(f).sourceNode(s).targetNode(t).sourceHandle("out").targetHandle("in").build());
    }

    private void replaceGraph(Workflow flow, GraphDto graph) {
        if (!validateGraph(graph).isEmpty()) throw new BusinessException("Flow graph is invalid.");
        connectionRepository.deleteAll(connectionRepository.findByWorkflowId(flow.getId()));
        nodeRepository.deleteAll(nodeRepository.findByWorkflowId(flow.getId()));
        Map<String,Node> saved = new HashMap<>();
        for (NodeDto dto: graph.nodes()) {
            NodeType type = NodeType.valueOf(dto.type().toUpperCase());
            PositionDto pos = dto.position()==null? new PositionDto(0,0) : dto.position();
            Node node = saveNode(flow, dto.id(), type, pos.x()==null?0:pos.x(), pos.y()==null?0:pos.y(), dto.config()==null?Map.of():dto.config());
            saved.put(dto.id(), node);
        }
        if (graph.edges()!=null) for (EdgeDto e: graph.edges()) saveEdge(flow, saved.get(e.source()), saved.get(e.target()));
    }
}