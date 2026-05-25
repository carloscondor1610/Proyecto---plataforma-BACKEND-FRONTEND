package com.company.project.repository;

import com.company.project.config.JpaAuditingConfig;
import com.company.project.domain.RefreshToken;
import com.company.project.domain.Role;
import com.company.project.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaAuditingConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RefreshTokenRepositoryTest extends AbstractContainerBaseTest {

    @Autowired private RefreshTokenRepository refreshTokenRepository;
    @Autowired private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
        user = userRepository.save(User.builder()
                .fullName("Token User")
                .email("token-user@example.com")
                .passwordHash("hash")
                .roles(Set.of(Role.USER))
                .enabled(true)
                .build());
    }

    @Test
    void shouldFindRefreshTokenWhenHashExistsAndIsNotRevoked() {
        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .tokenHash("hash-1")
                .expiresAt(Instant.now().plusSeconds(3600))
                .revoked(false)
                .build());

        Optional<RefreshToken> result = refreshTokenRepository.findByTokenHashAndRevokedFalse("hash-1");

        assertThat(result).isPresent();
        assertThat(result.get().getUser().getEmail()).isEqualTo("token-user@example.com");
    }

    @Test
    void shouldNotFindRefreshTokenWhenTokenIsRevoked() {
        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .tokenHash("hash-2")
                .expiresAt(Instant.now().plusSeconds(3600))
                .revoked(true)
                .build());

        Optional<RefreshToken> result = refreshTokenRepository.findByTokenHashAndRevokedFalse("hash-2");

        assertThat(result).isEmpty();
    }

    @Test
    void shouldRevokeAllActiveTokensByUser() {
        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .tokenHash("hash-3")
                .expiresAt(Instant.now().plusSeconds(3600))
                .revoked(false)
                .build());

        int updated = refreshTokenRepository.revokeAllActiveTokensByUser(user);

        assertThat(updated).isEqualTo(1);
        assertThat(refreshTokenRepository.findByTokenHashAndRevokedFalse("hash-3")).isEmpty();
    }
}
