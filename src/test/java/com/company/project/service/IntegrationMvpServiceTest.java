package com.company.project.service;

import com.company.project.domain.IntegrationType;
import com.company.project.domain.Project;
import com.company.project.domain.ProjectIntegration;
import com.company.project.domain.ProjectStatus;
import com.company.project.domain.Role;
import com.company.project.domain.User;
import com.company.project.dto.MvpDtos.GitHubModelKeyRequest;
import com.company.project.dto.MvpDtos.IntegrationConfigRequest;
import com.company.project.dto.MvpDtos.IntegrationResponse;
import com.company.project.repository.ProjectIntegrationRepository;
import com.company.project.security.AuthenticatedUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IntegrationMvpServiceTest {

    @Mock private ProjectAccessService accessService;
    @Mock private ProjectIntegrationRepository repository;
    @InjectMocks private IntegrationMvpService integrationMvpService;

    private AuthenticatedUser authenticatedUser() {
        User user = User.builder()
                .fullName("Owner")
                .email("owner@example.com")
                .passwordHash("hash")
                .roles(Set.of(Role.USER))
                .enabled(true)
                .build();
        user.setId(UUID.randomUUID());
        return new AuthenticatedUser(user);
    }

    private Project project() {
        Project project = Project.builder()
                .name("Project")
                .status(ProjectStatus.ACTIVE)
                .build();
        project.setId(UUID.randomUUID());
        return project;
    }

    @Test
    void shouldSaveGitHubModelsConfigWhenProjectExists() {
        UUID projectId = UUID.randomUUID();
        AuthenticatedUser user = authenticatedUser();
        when(accessService.requireProject(projectId, user)).thenReturn(project());
        when(repository.findByProjectIdAndType(projectId, IntegrationType.GITHUB_MODELS)).thenReturn(Optional.empty());
        when(repository.save(any(ProjectIntegration.class))).thenAnswer(invocation -> invocation.getArgument(0));

        IntegrationResponse response = integrationMvpService.saveGitHubModelsConfig(projectId, user, new GitHubModelKeyRequest("token"));

        assertThat(response.provider()).isEqualTo("github-models");
        assertThat(response.status()).isEqualTo("CONNECTED");
        verify(repository).save(any(ProjectIntegration.class));
    }

    @Test
    void shouldSaveCalendarConfigWhenProjectExists() {
        UUID projectId = UUID.randomUUID();
        AuthenticatedUser user = authenticatedUser();
        when(accessService.requireProject(projectId, user)).thenReturn(project());
        when(repository.findByProjectIdAndType(projectId, IntegrationType.CALENDAR)).thenReturn(Optional.empty());
        when(repository.save(any(ProjectIntegration.class))).thenAnswer(invocation -> invocation.getArgument(0));

        IntegrationConfigRequest request = new IntegrationConfigRequest(Map.of("calendarId", "primary"));
        IntegrationResponse response = integrationMvpService.saveIntegration(projectId, user, "calendar", request.config());

        assertThat(response.type()).isEqualTo("CALENDAR");
        assertThat(response.provider()).isEqualTo("calendar");
        verify(repository).save(any(ProjectIntegration.class));
    }
}
