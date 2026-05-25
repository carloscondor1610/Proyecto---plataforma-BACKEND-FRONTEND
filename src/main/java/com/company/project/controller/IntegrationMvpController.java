package com.company.project.controller;

import com.company.project.api.ApiResponse;
import com.company.project.dto.MvpDtos.*;
import com.company.project.security.AuthenticatedUser;
import com.company.project.service.IntegrationMvpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/projects/{projectId}/integrations")
@PreAuthorize("hasRole('USER')")
public class IntegrationMvpController {

    private final IntegrationMvpService service;

    @PostMapping("/github-models/apikey")
    public ResponseEntity<ApiResponse<IntegrationResponse>> saveGitHubModelsConfig(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody GitHubModelKeyRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("GitHub Models API key saved successfully", service.saveGitHubModelsConfig(projectId, user, request)));
    }

    @PostMapping("/{type}/config")
    public ResponseEntity<ApiResponse<IntegrationResponse>> saveIntegrationConfig(
            @PathVariable UUID projectId,
            @PathVariable String type,
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestBody(required = false) IntegrationConfigRequest request) {
        Map<String, Object> config = request == null || request.config() == null ? Map.of() : request.config();
        return ResponseEntity.ok(ApiResponse.ok("Integration configuration saved successfully", service.saveIntegration(projectId, user, type, config)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ListResponse<IntegrationResponse>>> list(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(ApiResponse.ok("Integrations retrieved successfully", service.list(projectId, user)));
    }

    @PostMapping("/github-models/test")
    public ResponseEntity<ApiResponse<GitHubModelTestResponse>> testGitHubModels(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(ApiResponse.ok("GitHub Models connection test completed", service.testGitHubModels(projectId, user)));
    }

    @PostMapping("/{type}/test")
    public ResponseEntity<ApiResponse<IntegrationTestResponse>> testIntegration(
            @PathVariable UUID projectId,
            @PathVariable String type,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(ApiResponse.ok("Integration test completed", service.testIntegration(projectId, user, type)));
    }
}
