package com.company.project.repository;

import com.company.project.config.JpaAuditingConfig;
import com.company.project.domain.IntegrationType;
import com.company.project.domain.Project;
import com.company.project.domain.ProjectIntegration;
import com.company.project.domain.ProjectStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaAuditingConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProjectIntegrationRepositoryTest extends AbstractContainerBaseTest {

    @Autowired private ProjectRepository projectRepository;
    @Autowired private ProjectIntegrationRepository integrationRepository;

    private Project project;

    @BeforeEach
    void setUp() {
        integrationRepository.deleteAll();
        projectRepository.deleteAll();
        project = projectRepository.save(Project.builder()
                .name("Integration Project")
                .description("Project with integrations")
                .status(ProjectStatus.ACTIVE)
                .build());
    }

    @Test
    void shouldFindIntegrationsByProjectId() {
        integrationRepository.save(ProjectIntegration.builder()
                .project(project)
                .name("github-models API")
                .type(IntegrationType.GITHUB_MODELS)
                .configuration(Map.of("status", "CONNECTED"))
                .enabled(true)
                .build());

        List<ProjectIntegration> result = integrationRepository.findByProjectId(project.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo(IntegrationType.GITHUB_MODELS);
    }

    @Test
    void shouldFindIntegrationByProjectIdAndType() {
        integrationRepository.save(ProjectIntegration.builder()
                .project(project)
                .name("calendar API")
                .type(IntegrationType.CALENDAR)
                .configuration(Map.of("calendarId", "primary"))
                .enabled(true)
                .build());

        Optional<ProjectIntegration> result = integrationRepository.findByProjectIdAndType(project.getId(), IntegrationType.CALENDAR);

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("calendar API");
    }
}
