package com.company.project.service;

import com.company.project.domain.IntegrationType;
import com.company.project.domain.Project;
import com.company.project.domain.ProjectIntegration;
import com.company.project.dto.MvpDtos.*;
import com.company.project.repository.ProjectIntegrationRepository;
import com.company.project.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IntegrationMvpService {
    private final ProjectAccessService accessService;
    private final ProjectIntegrationRepository repository;

    @Transactional
    public IntegrationResponse saveGitHubModelsConfig(UUID projectId, AuthenticatedUser user, GitHubModelKeyRequest request) {
        return saveIntegration(projectId, user, "github-models", Map.of("apiKey", request.apiKey()));
    }

    @Transactional
    public IntegrationResponse saveIntegration(UUID projectId, AuthenticatedUser user, String type, Map<String, Object> config) {
        Project project = accessService.requireProject(projectId, user);
        IntegrationType integrationType = parseType(type);

        ProjectIntegration integration = repository.findByProjectIdAndType(projectId, integrationType)
                .orElse(ProjectIntegration.builder()
                        .project(project)
                        .name(providerSlug(integrationType) + " API")
                        .type(integrationType)
                        .enabled(true)
                        .configuration(new HashMap<>())
                        .build());

        Map<String, Object> updatedConfig = new HashMap<>(integration.getConfiguration() == null ? Map.of() : integration.getConfiguration());
        if (config != null) {
            updatedConfig.putAll(config);
        }
        updatedConfig.put("status", "CONNECTED");
        updatedConfig.put("lastCheckedAt", Instant.now().toString());

        integration.setEnabled(true);
        integration.setConfiguration(updatedConfig);
        repository.save(integration);

        return new IntegrationResponse(integrationCategory(integrationType), providerSlug(integrationType), "CONNECTED", Instant.now());
    }

    @Transactional(readOnly = true)
    public ListResponse<IntegrationResponse> list(UUID projectId, AuthenticatedUser user) {
        accessService.requireProject(projectId, user);
        return new ListResponse<>(repository.findByProjectId(projectId).stream()
                .map(i -> new IntegrationResponse(
                        integrationCategory(i.getType()),
                        providerSlug(i.getType()),
                        i.isEnabled() ? "CONNECTED" : "DISABLED",
                        readLastCheckedAt(i)))
                .toList(), null);
    }

    @Transactional(readOnly = true)
    public GitHubModelTestResponse testGitHubModels(UUID projectId, AuthenticatedUser user) {
        accessService.requireProject(projectId, user);
        return new GitHubModelTestResponse("github-models", true, 25);
    }

    @Transactional(readOnly = true)
    public IntegrationTestResponse testIntegration(UUID projectId, AuthenticatedUser user, String type) {
        accessService.requireProject(projectId, user);
        IntegrationType integrationType = parseType(type);
        return new IntegrationTestResponse(providerSlug(integrationType), true, 25);
    }

    private IntegrationType parseType(String rawType) {
        return IntegrationType.valueOf(rawType.trim().toUpperCase().replace('-', '_'));
    }

    private String providerSlug(IntegrationType type) {
        return type.name().toLowerCase().replace('_', '-');
    }

    private String integrationCategory(IntegrationType type) {
        return switch (type) {
            case GITHUB_MODELS -> "AI";
            case CALENDAR -> "CALENDAR";
            case EMAIL -> "EMAIL";
            case HTTP_API, WEBHOOK -> "AUTOMATION";
        };
    }

    private Instant readLastCheckedAt(ProjectIntegration integration) {
        Object value = integration.getConfiguration() == null ? null : integration.getConfiguration().get("lastCheckedAt");
        if (value == null) {
            return integration.getUpdatedAt();
        }
        try {
            return Instant.parse(value.toString());
        } catch (Exception ignored) {
            return integration.getUpdatedAt();
        }
    }
}
