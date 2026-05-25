package com.company.project.service;

import com.company.project.domain.PasswordResetToken;
import com.company.project.domain.RefreshToken;
import com.company.project.domain.Role;
import com.company.project.domain.User;
import com.company.project.domain.UserRegisteredEvent;
import com.company.project.dto.AuthResponse;
import com.company.project.dto.ForgotPasswordRequest;
import com.company.project.dto.LoginRequest;
import com.company.project.dto.RegisterRequest;
import com.company.project.dto.ResetPasswordRequest;
import com.company.project.dto.UserProfileResponse;
import com.company.project.exception.BusinessException;
import com.company.project.exception.ResourceNotFoundException;
import com.company.project.mapper.UserMapper;
import com.company.project.repository.PasswordResetTokenRepository;
import com.company.project.repository.UserRepository;
import com.company.project.security.AuthenticatedUser;
import com.company.project.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final UserMapper userMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessException("Email is already registered");
        }
        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.password()))
                .roles(Set.of(Role.USER))
                .enabled(true)
                .build();
        User savedUser = userRepository.save(user);
        eventPublisher.publishEvent(new UserRegisteredEvent(savedUser.getId(), savedUser.getEmail(), savedUser.getFullName(), Instant.now()));
        AuthenticatedUser authenticatedUser = new AuthenticatedUser(savedUser);
        String accessToken = jwtService.generateAccessToken(authenticatedUser);
        String refreshToken = refreshTokenService.createRefreshToken(savedUser);
        return toAuthResponse(savedUser, accessToken, refreshToken);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );
        AuthenticatedUser principal = (AuthenticatedUser) authentication.getPrincipal();
        User user = userRepository.findByEmail(principal.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = refreshTokenService.createRefreshToken(user);
        return toAuthResponse(user, accessToken, refreshToken);
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        RefreshToken refreshToken = refreshTokenService.validateRefreshToken(rawRefreshToken);
        User user = refreshToken.getUser();
        if (!user.isEnabled()) throw new BusinessException("User account is disabled");
        refreshToken.setRevoked(true);
        AuthenticatedUser authenticatedUser = new AuthenticatedUser(user);
        String newAccessToken = jwtService.generateAccessToken(authenticatedUser);
        String newRefreshToken = refreshTokenService.createRefreshToken(user);
        return toAuthResponse(user, newAccessToken, newRefreshToken);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revokeToken(rawRefreshToken);
    }

    @Transactional
    public void requestPasswordReset(ForgotPasswordRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        userRepository.findByEmail(normalizedEmail).ifPresent(user -> {
            passwordResetTokenRepository.markAllActiveTokensAsUsedByUser(user);

            String rawToken = UUID.randomUUID() + "." + UUID.randomUUID();
            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .user(user)
                    .tokenHash(refreshTokenService.hashToken(rawToken))
                    .expiresAt(Instant.now().plusSeconds(30 * 60))
                    .used(false)
                    .build();

            passwordResetTokenRepository.save(resetToken);
            emailService.sendPasswordResetEmail(user.getEmail(), user.getFullName(), rawToken);
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenHashAndUsedFalse(
                        refreshTokenService.hashToken(request.token()))
                .orElseThrow(() -> new BusinessException("Invalid or expired password reset token"));

        if (resetToken.getExpiresAt().isBefore(Instant.now())) {
            resetToken.setUsed(true);
            passwordResetTokenRepository.save(resetToken);
            throw new BusinessException("Invalid or expired password reset token");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        resetToken.setUsed(true);

        userRepository.save(user);
        passwordResetTokenRepository.save(resetToken);
        refreshTokenService.revokeAllUserTokens(user);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(AuthenticatedUser authenticatedUser) {
        User user = userRepository.findByEmail(authenticatedUser.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toProfileResponse(user);
    }

    private AuthResponse toAuthResponse(User user, String accessToken, String refreshToken) {
        return new AuthResponse(user.getId(), user.getFullName(), user.getEmail(),
                user.getRoles(), accessToken, refreshToken, "Bearer", jwtService.getAccessTokenExpirationSeconds());
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}