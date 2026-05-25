package com.company.project.repository;

import com.company.project.config.JpaAuditingConfig;
import com.company.project.domain.Project;
import com.company.project.domain.ProjectStatus;
import com.company.project.domain.Workflow;
import com.company.project.domain.WorkflowStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaAuditingConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class WorkflowRepositoryTest extends AbstractContainerBaseTest {

    @Autowired private ProjectRepository projectRepository;
    @Autowired private WorkflowRepository workflowRepository;

    private Project project;
    private Workflow workflow;

    @BeforeEach
    void setUp() {
        workflowRepository.deleteAll();
        projectRepository.deleteAll();
        project = projectRepository.save(Project.builder()
                .name("Workflow Project")
                .status(ProjectStatus.ACTIVE)
                .build());
        workflow = workflowRepository.save(Workflow.builder()
                .project(project)
                .name("Main Flow")
                .status(WorkflowStatus.DRAFT)
                .versionNumber(1)
                .build());
    }

    @Test
    void shouldFindWorkflowsByProjectWhenNotDeleted() {
        List<Workflow> result = workflowRepository.findByProjectIdAndDeletedFalseOrderByUpdatedAtDesc(project.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Main Flow");
    }

    @Test
    void shouldFindWorkflowByIdAndProjectWhenNotDeleted() {
        Optional<Workflow> result = workflowRepository.findByIdAndProjectIdAndDeletedFalse(workflow.getId(), project.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getStatus()).isEqualTo(WorkflowStatus.DRAFT);
    }

    @Test
    void shouldCountWorkflowsByProjectWhenNotDeleted() {
        long count = workflowRepository.countByProjectIdAndDeletedFalse(project.getId());

        assertThat(count).isEqualTo(1);
    }
}
