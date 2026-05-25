package com.company.project.controller;

import com.company.project.api.ApiResponse;
import com.company.project.dto.MvpDtos.*;
import com.company.project.service.ProjectMvpService;
import com.company.project.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class ProjectMvpController {

    private final ProjectMvpService service;

    @GetMapping("/me/home")
    public ResponseEntity<ApiResponse<HomeResponse>> home(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(ApiResponse.ok("Home dashboard retrieved", service.home(user)));
    }

    @GetMapping("/projects")
    public ResponseEntity<ApiResponse<ListResponse<ProjectResponse>>> list(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok("Projects retrieved successfully", service.list(user, query, status)));
    }

    @PostMapping("/projects")
    public ResponseEntity<ApiResponse<ProjectResponse>> create(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CreateProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Project created successfully", service.create(user, request)));
    }

    @GetMapping("/projects/{projectId}")
    public ResponseEntity<ApiResponse<ProjectResponse>> get(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.ok("Project retrieved", service.get(user, projectId)));
    }

    @PatchMapping("/projects/{projectId}")
    public ResponseEntity<ApiResponse<ProjectResponse>> update(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID projectId,
            @Valid @RequestBody UpdateProjectRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Project updated successfully", service.update(user, projectId, request)));
    }
}