package com.company.project.service;

import com.company.project.domain.PasswordResetToken;
import com.company.project.domain.Role;
import com.company.project.domain.User;
import com.company.project.dto.AuthResponse;
import com.company.project.dto.ForgotPasswordRequest;
import com.company.project.dto.LoginRequest;
import com.company.project.dto.RegisterRequest;
import com.company.project.dto.ResetPasswordRequest;
import com.company.project.exception.BusinessException;
import com.company.project.mapper.UserMapper;
import com.company.project.repository.PasswordResetTokenRepository;
import com.company.project.repository.UserRepository;
import com.company.project.security.AuthenticatedUser;
import com.company.project.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private User userWithId(String fullName, String email) {
        User user = User.builder()
                .fullName(fullName)
                .email(email)
                .passwordHash("encoded")
                .roles(Set.of(Role.USER))
                .enabled(true)
                .build();
        user.setId(UUID.randomUUID());
        return user;
    }

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;
    @Mock private RefreshTokenService refreshTokenService;
    @Mock private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock private EmailService emailService;
    @Mock private UserMapper userMapper;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks private AuthService authService;

    @Test
    void shouldRegisterUserWhenEmailIsUnique() {
        RegisterRequest request = new RegisterRequest("John Doe", "john@example.com", "password123");
        User mockUser = userWithId("John Doe", "john@example.com");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(mockUser);
        when(jwtService.generateAccessToken(any())).thenReturn("access-token");
        when(refreshTokenService.createRefreshToken(any())).thenReturn("refresh-token");
        when(jwtService.getAccessTokenExpirationSeconds()).thenReturn(900L);

        AuthResponse response = authService.register(request);

        assertThat(response.email()).isEqualTo("john@example.com");
        assertThat(response.accessToken()).isEqualTo("access-token");
        verify(eventPublisher).publishEvent(any(Object.class));
    }

    @Test
    void shouldThrowBusinessExceptionWhenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest("Jane", "existing@example.com", "password123");
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Email is already registered");
    }

    @Test
    void shouldLoginSuccessfullyWhenCredentialsAreValid() {
        LoginRequest request = new LoginRequest("john@example.com", "password123");
        User mockUser = userWithId("John", "john@example.com");
        AuthenticatedUser principal = new AuthenticatedUser(mockUser);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(principal, null);

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(mockUser));
        when(jwtService.generateAccessToken(any())).thenReturn("access-token");
        when(refreshTokenService.createRefreshToken(any())).thenReturn("refresh-token");
        when(jwtService.getAccessTokenExpirationSeconds()).thenReturn(900L);

        AuthResponse response = authService.login(request);

        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.email()).isEqualTo("john@example.com");
    }
    @Test
    void shouldRequestPasswordResetWhenEmailExists() {
        ForgotPasswordRequest request = new ForgotPasswordRequest("john@example.com");
        User mockUser = userWithId("John", "john@example.com");

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(mockUser));
        when(refreshTokenService.hashToken(any())).thenReturn("hashed-token");
        when(passwordResetTokenRepository.save(any(PasswordResetToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        authService.requestPasswordReset(request);

        verify(passwordResetTokenRepository).markAllActiveTokensAsUsedByUser(mockUser);
        verify(passwordResetTokenRepository).save(any(PasswordResetToken.class));
        verify(emailService).sendPasswordResetEmail(eq("john@example.com"), eq("John"), any());
    }

    @Test
    void shouldResetPasswordWhenTokenIsValid() {
        User mockUser = userWithId("John", "john@example.com");
        PasswordResetToken token = PasswordResetToken.builder()
                .user(mockUser)
                .tokenHash("hashed-token")
                .expiresAt(Instant.now().plusSeconds(600))
                .used(false)
                .build();

        when(refreshTokenService.hashToken("raw-token")).thenReturn("hashed-token");
        when(passwordResetTokenRepository.findByTokenHashAndUsedFalse("hashed-token")).thenReturn(Optional.of(token));
        when(passwordEncoder.encode("newPassword123")).thenReturn("new-encoded");

        authService.resetPassword(new ResetPasswordRequest("raw-token", "newPassword123"));

        assertThat(mockUser.getPasswordHash()).isEqualTo("new-encoded");
        assertThat(token.isUsed()).isTrue();
        verify(userRepository).save(mockUser);
        verify(passwordResetTokenRepository).save(token);
        verify(refreshTokenService).revokeAllUserTokens(mockUser);
    }

}
