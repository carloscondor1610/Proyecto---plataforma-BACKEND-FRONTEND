package com.company.project.service;

import com.company.project.domain.RefreshToken;
import com.company.project.domain.Role;
import com.company.project.domain.User;
import com.company.project.exception.BusinessException;
import com.company.project.repository.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock private RefreshTokenRepository refreshTokenRepository;
    @InjectMocks private RefreshTokenService refreshTokenService;

    private User mockUser() {
        User user = User.builder()
                .fullName("Test")
                .email("test@example.com")
                .passwordHash("h")
                .roles(Set.of(Role.USER))
                .enabled(true)
                .build();
        user.setId(UUID.randomUUID());
        return user;
    }

    @Test
    void shouldCreateRefreshTokenWhenUserIsValid() {
        ReflectionTestUtils.setField(refreshTokenService, "refreshTokenExpirationDays", 7L);
        User user = mockUser();
        when(refreshTokenRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        String token = refreshTokenService.createRefreshToken(user);

        assertThat(token).isNotBlank();
        verify(refreshTokenRepository).save(any());
    }

    @Test
    void shouldThrowExceptionWhenRefreshTokenIsInvalid() {
        when(refreshTokenRepository.findByTokenHashAndRevokedFalse(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> refreshTokenService.validateRefreshToken("invalid-token"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid refresh token");
    }

    @Test
    void shouldThrowExceptionWhenRefreshTokenIsExpired() {
        User user = mockUser();
        RefreshToken expired = RefreshToken.builder().user(user).tokenHash("h")
                .expiresAt(Instant.now().minusSeconds(3600)).revoked(false).build();
        when(refreshTokenRepository.findByTokenHashAndRevokedFalse(any())).thenReturn(Optional.of(expired));

        assertThatThrownBy(() -> refreshTokenService.validateRefreshToken("any-token"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("expired");
    }
}
