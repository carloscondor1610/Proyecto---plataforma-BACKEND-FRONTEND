package com.company.project.repository;

import com.company.project.config.JpaAuditingConfig;
import com.company.project.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaAuditingConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProjectRepositoryTest extends AbstractContainerBaseTest {

    @Autowired private ProjectRepository projectRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ProjectMemberRepository memberRepository;

    private User user;
    private Project project;

    @BeforeEach
    void setUp() {
        memberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
        user = userRepository.save(User.builder().fullName("Alice").email("alice@test.com")
                .passwordHash("hash").roles(Set.of(Role.USER)).enabled(true).build());
        project = projectRepository.save(Project.builder().name("Test Project")
                .description("Desc").status(ProjectStatus.ACTIVE).build());
        memberRepository.save(ProjectMember.builder().project(project).user(user).role(ProjectRole.OWNER).build());
    }

    @Test
    void shouldFindVisibleProjectsWhenUserIsMember() {
        List<Project> projects = projectRepository.findVisibleProjects(user.getId(), null, null);
        assertThat(projects).hasSize(1);
        assertThat(projects.get(0).getName()).isEqualTo("Test Project");
    }

    @Test
    void shouldReturnEmptyWhenUserHasNoProjects() {
        User other = userRepository.save(User.builder().fullName("Bob").email("bob@test.com")
                .passwordHash("hash").roles(Set.of(Role.USER)).enabled(true).build());
        List<Project> projects = projectRepository.findVisibleProjects(other.getId(), null, null);
        assertThat(projects).isEmpty();
    }

    @Test
    void shouldFilterProjectsByNameQuery() {
        List<Project> projects = projectRepository.findVisibleProjects(user.getId(), "Test", null);
        assertThat(projects).hasSize(1);
    }

    @Test
    void shouldFilterProjectsByStatus() {
        List<Project> projects = projectRepository.findVisibleProjects(user.getId(), null, ProjectStatus.ACTIVE);
        assertThat(projects).hasSize(1);
    }

    @Test
    void shouldNotReturnDeletedProjects() {
        project.setDeleted(true);
        projectRepository.save(project);
        List<Project> projects = projectRepository.findVisibleProjects(user.getId(), null, null);
        assertThat(projects).isEmpty();
    }
}
