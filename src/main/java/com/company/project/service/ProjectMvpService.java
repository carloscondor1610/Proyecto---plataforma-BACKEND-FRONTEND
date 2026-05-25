package com.company.project.service;

import com.company.project.exception.ResourceNotFoundException;
import com.company.project.domain.ExecutionStatus;
import com.company.project.domain.WorkflowExecution;
import com.company.project.repository.WorkflowExecutionRepository;
import com.company.project.dto.MvpDtos.*;
import com.company.project.domain.*;
import com.company.project.repository.*;
import com.company.project.security.AuthenticatedUser;
import com.company.project.domain.User;
import com.company.project.repository.UserRepository;
import com.company.project.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ProjectMvpService {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final WorkflowRepository workflowRepository;
    private final WorkflowExecutionRepository executionRepository;
    private final UserRepository userRepository;
    private final ProjectAccessService accessService;
    private final com.company.project.mapper.ProjectMapper projectMapper;

    @Transactional(readOnly = true)
    public ListResponse<ProjectResponse> list(AuthenticatedUser user, String query, String status) {
        ProjectStatus ps = (status == null || status.isBlank()) ? null : ProjectStatus.valueOf(status.toUpperCase());
        String safeQuery = query == null ? "" : query.trim();
        return new ListResponse<>(projectRepository.findVisibleProjects(user.getId(), safeQuery, ps).stream().map(projectMapper::toResponse).toList(), null);
    }

    @Transactional
    public ProjectResponse create(AuthenticatedUser user, CreateProjectRequest request) {
        User owner = userRepository.findById(user.getId()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Project project = Project.builder().name(request.name().trim()).description(request.description()).status(ProjectStatus.ACTIVE).build();
        Project saved = projectRepository.save(project);
        memberRepository.save(ProjectMember.builder().project(saved).user(owner).role(ProjectRole.OWNER).build());
        return projectMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProjectResponse get(AuthenticatedUser user, UUID projectId) {
        return projectMapper.toResponse(accessService.requireProject(projectId, user));
    }

    @Transactional
    public ProjectResponse update(AuthenticatedUser user, UUID projectId, UpdateProjectRequest request) {
        Project project = accessService.requireProject(projectId, user);
        if (request.name() != null && !request.name().isBlank()) project.setName(request.name().trim());
        if (request.description() != null) project.setDescription(request.description());
        return projectMapper.toResponse(project);
    }

    @Transactional(readOnly = true)
    public HomeResponse home(AuthenticatedUser user) {
        List<ProjectResponse> projects = list(user, null, null).items().stream().limit(5).toList();
        List<ExecutionResponse> executions = projects.stream()
                .flatMap(p -> executionRepository.findByWorkflowProjectIdOrderByCreatedAtDesc(p.id()).stream())
                .limit(5).map(projectMapper::toExecution).toList();

        Map<String, Long> health = Map.of(
                "ok", projects.stream().filter(p -> "ACTIVE".equals(p.status())).count(),
                "warning", projects.stream().filter(p -> "WARNING".equals(p.status())).count(),
                "error", projects.stream().filter(p -> "ERROR".equals(p.status())).count()
        );

        Map<String, Object> resume = projects.isEmpty() ? Map.of() : Map.of("projectId", projects.get(0).id(), "route", "/projects/" + projects.get(0).id());
        return new HomeResponse(health, projects, executions, resume);
    }
}