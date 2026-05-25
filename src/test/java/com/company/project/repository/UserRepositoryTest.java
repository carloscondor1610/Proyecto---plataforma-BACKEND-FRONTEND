package com.company.project.repository;

import com.company.project.config.JpaAuditingConfig;
import com.company.project.domain.Role;
import com.company.project.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaAuditingConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest extends AbstractContainerBaseTest {

    @Autowired
    private UserRepository userRepository;

    private User savedUser;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        savedUser = userRepository.save(User.builder()
                .fullName("John Doe").email("john@example.com")
                .passwordHash("hashed").roles(Set.of(Role.USER)).enabled(true).build());
    }

    @Test
    void shouldFindUserByEmailWhenUserExists() {
        Optional<User> result = userRepository.findByEmail("john@example.com");
        assertThat(result).isPresent();
        assertThat(result.get().getFullName()).isEqualTo("John Doe");
    }

    @Test
    void shouldReturnEmptyWhenUserEmailNotFound() {
        Optional<User> result = userRepository.findByEmail("nonexistent@example.com");
        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnTrueWhenEmailExists() {
        assertThat(userRepository.existsByEmail("john@example.com")).isTrue();
    }

    @Test
    void shouldReturnFalseWhenEmailDoesNotExist() {
        assertThat(userRepository.existsByEmail("missing@example.com")).isFalse();
    }

    @Test
    void shouldSaveAndRetrieveUserById() {
        Optional<User> result = userRepository.findById(savedUser.getId());
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("john@example.com");
    }

    @Test
    void shouldDeleteUserWhenCalled() {
        userRepository.delete(savedUser);
        assertThat(userRepository.findByEmail("john@example.com")).isEmpty();
    }
}
