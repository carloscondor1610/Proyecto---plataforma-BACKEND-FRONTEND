package com.company.project.mapper;

import com.company.project.domain.Project;
import com.company.project.domain.WorkflowExecution;
import com.company.project.domain.ExecutionStatus;
import com.company.project.dto.MvpDtos.ProjectResponse;
import com.company.project.dto.MvpDtos.ExecutionResponse;
import com.company.project.repository.ProjectMemberRepository;
import com.company.project.repository.WorkflowRepository;
import com.company.project.repository.WorkflowExecutionRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public abstract class ProjectMapper {

    @Autowired
    protected ProjectMemberRepository memberRepository;

    @Autowired
    protected WorkflowRepository workflowRepository;

    @Autowired
    protected WorkflowExecutionRepository executionRepository;

    @Mapping(target = "status", expression = "java(p.getStatus().name())")
    @Mapping(target = "membersCount", expression = "java(memberRepository.countByProjectId(p.getId()))")
    @Mapping(target = "flowsCount", expression = "java(workflowRepository.countByProjectIdAndDeletedFalse(p.getId()))")
    @Mapping(target = "lastExecutionStatus", expression = "java(getLastExecutionStatus(p))")
    @Mapping(target = "lastActivityAt", source = "updatedAt")
    public abstract ProjectResponse toResponse(Project p);

    @Mapping(target = "projectId", source = "workflow.project.id")
    @Mapping(target = "flowId", source = "workflow.id")
    @Mapping(target = "status", expression = "java(status(e.getStatus()))")
    @Mapping(target = "mode", constant = "SIMULATION")
    @Mapping(target = "durationMs", expression = "java(duration(e))")
    @Mapping(target = "startedAt", source = "startedAt")
    @Mapping(target = "endedAt", source = "completedAt")
    public abstract ExecutionResponse toExecution(WorkflowExecution e);

    protected String getLastExecutionStatus(Project p) {
        List<WorkflowExecution> ex = executionRepository.findByWorkflowProjectIdOrderByCreatedAtDesc(p.getId());
        return ex.isEmpty() ? null : status(ex.get(0).getStatus());
    }

    protected String status(ExecutionStatus status) {
        return status == ExecutionStatus.COMPLETED ? "SUCCESS" : status == ExecutionStatus.PENDING ? "QUEUED" : status.name();
    }

    protected Long duration(WorkflowExecution e) {
        return e.getStartedAt() != null && e.getCompletedAt() != null ? e.getCompletedAt().toEpochMilli() - e.getStartedAt().toEpochMilli() : null;
    }
}