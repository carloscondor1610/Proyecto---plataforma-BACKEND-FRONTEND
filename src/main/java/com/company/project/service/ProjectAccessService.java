package com.company.project.service;

import com.company.project.exception.ResourceNotFoundException;
import com.company.project.domain.Project;
import com.company.project.repository.ProjectMemberRepository;
import com.company.project.repository.ProjectRepository;
import com.company.project.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectAccessService {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public Project requireProject(UUID projectId, AuthenticatedUser user) {
        Project project = projectRepository.findById(projectId)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        return project;
    }
}