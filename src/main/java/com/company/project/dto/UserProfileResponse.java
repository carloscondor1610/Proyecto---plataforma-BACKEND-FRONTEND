package com.company.project.dto;

import com.company.project.domain.Role;

import java.util.Set;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String fullName,
        String email,
        Set<Role> roles,
        boolean enabled
) {
}