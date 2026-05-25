package com.company.project.dto;

import com.company.project.domain.Role;

import java.util.Set;
import java.util.UUID;

public record AuthResponse(
        UUID userId,
        String fullName,
        String email,
        Set<Role> roles,
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds
) {
}