package com.company.project.service;

import com.company.project.domain.*;
import com.company.project.dto.MvpDtos.*;
import com.company.project.exception.ResourceNotFoundException;
import com.company.project.mapper.ProjectMapper;
import com.company.project.repository.*;
import com.company.project.security.AuthenticatedUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectMvpServiceTest {

    @Mock private ProjectRepository projectRepository;
    @Mock private ProjectMemberRepository memberRepository;
    @Mock private WorkflowRepository workflowRepository;
    @Mock private WorkflowExecutionRepository executionRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProjectAccessService accessService;
    @Mock private ProjectMapper projectMapper;

    @InjectMocks private ProjectMvpService projectMvpService;

    private User userWithId(String fullName, String email, UUID id) {
        User user = User.builder()
                .fullName(fullName)
                .email(email)
                .passwordHash("h")
                .roles(Set.of(Role.USER))
                .enabled(true)
                .build();
        user.setId(id);
        return user;
    }

    private AuthenticatedUser mockUser() {
        return new AuthenticatedUser(userWithId("Alice", "alice@test.com", UUID.randomUUID()));
    }

    @Test
    void shouldCreateProjectWhenRequestIsValid() {
        AuthenticatedUser user = mockUser();
        CreateProjectRequest req = new CreateProjectRequest("My Project", "Desc");
        User dbUser = userWithId("Alice", "alice@test.com", user.getId());
        Project savedProject = Project.builder().name("My Project").description("Desc").status(ProjectStatus.ACTIVE).build();
        ProjectResponse expectedResponse = new ProjectResponse(UUID.randomUUID(), "My Project", "Desc", "ACTIVE", 1, 0, null, null, null, null);

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(dbUser));
        when(projectRepository.save(any())).thenReturn(savedProject);
        when(memberRepository.save(any())).thenReturn(null);
        when(projectMapper.toResponse(any())).thenReturn(expectedResponse);

        ProjectResponse result = projectMvpService.create(user, req);
        assertThat(result.name()).isEqualTo("My Project");
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenUserNotFoundOnCreate() {
        AuthenticatedUser user = mockUser();
        CreateProjectRequest req = new CreateProjectRequest("Proj", "Desc");
        when(userRepository.findById(user.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectMvpService.create(user, req))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldReturnProjectListWhenUserHasProjects() {
        AuthenticatedUser user = mockUser();
        Project p = Project.builder().name("P").status(ProjectStatus.ACTIVE).build();
        ProjectResponse pr = new ProjectResponse(UUID.randomUUID(), "P", null, "ACTIVE", 1, 0, null, null, null, null);

        when(projectRepository.findVisibleProjects(any(), any(), any())).thenReturn(List.of(p));
        when(projectMapper.toResponse(any())).thenReturn(pr);

        ListResponse<ProjectResponse> result = projectMvpService.list(user, null, null);
        assertThat(result.items()).hasSize(1);
    }
}
