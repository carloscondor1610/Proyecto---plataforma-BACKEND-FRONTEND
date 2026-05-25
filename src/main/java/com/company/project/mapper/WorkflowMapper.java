package com.company.project.mapper;

import com.company.project.domain.Workflow;
import com.company.project.domain.Node;
import com.company.project.domain.NodeConnection;
import com.company.project.dto.MvpDtos.FlowSummaryResponse;
import com.company.project.dto.MvpDtos.FlowDetailResponse;
import com.company.project.dto.MvpDtos.GraphDto;
import com.company.project.dto.MvpDtos.NodeDto;
import com.company.project.dto.MvpDtos.EdgeDto;
import com.company.project.dto.MvpDtos.PositionDto;
import com.company.project.repository.NodeRepository;
import com.company.project.repository.NodeConnectionRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public abstract class WorkflowMapper {

    @Autowired
    protected NodeRepository nodeRepository;

    @Autowired
    protected NodeConnectionRepository connectionRepository;

    public abstract FlowSummaryResponse toSummary(Workflow flow);

    @Mapping(target = "graph", expression = "java(getGraphDto(flow))")
    public abstract FlowDetailResponse toDetail(Workflow flow);

    protected GraphDto getGraphDto(Workflow flow) {
        List<Node> nodes = nodeRepository.findByWorkflowId(flow.getId());
        List<NodeDto> nodeDtos = nodes.stream().map(n -> new NodeDto(
                n.getId().toString(),
                n.getType().name(),
                new PositionDto(n.getPositionX(), n.getPositionY()),
                n.getConfiguration()
        )).toList();

        List<EdgeDto> edges = connectionRepository.findByWorkflowId(flow.getId()).stream().map(e -> new EdgeDto(
                e.getId().toString(),
                e.getSourceNode().getId().toString(),
                e.getTargetNode().getId().toString()
        )).toList();

        return new GraphDto(nodeDtos, edges, Map.of("x", 0, "y", 0, "zoom", 1.0));
    }
}