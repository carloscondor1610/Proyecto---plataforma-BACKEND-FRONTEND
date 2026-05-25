package com.company.project.controller;

import com.company.project.api.ApiResponse;
import com.company.project.dto.MvpDtos.*;
import com.company.project.service.FlowMvpService;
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
@RequestMapping("/projects/{projectId}/flows")
@PreAuthorize("hasRole('USER')")
public class FlowMvpController {
    private final FlowMvpService service;

    @GetMapping
    public ResponseEntity<ApiResponse<ListResponse<FlowSummaryResponse>>> list(@PathVariable UUID projectId, @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(ApiResponse.ok("Flows retrieved successfully", service.list(projectId, user)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FlowSummaryResponse>> create(@PathVariable UUID projectId, @AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody CreateFlowRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Flow created successfully", service.create(projectId, user, request)));
    }

    @GetMapping("/{flowId}")
    public ResponseEntity<ApiResponse<FlowDetailResponse>> get(@PathVariable UUID projectId, @PathVariable UUID flowId, @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(ApiResponse.ok("Flow retrieved successfully", service.get(projectId, flowId, user)));
    }

    @PutMapping("/{flowId}")
    public ResponseEntity<ApiResponse<FlowDetailResponse>> save(@PathVariable UUID projectId, @PathVariable UUID flowId, @AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody SaveFlowRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Flow saved successfully", service.save(projectId, flowId, user, request)));
    }

    @PostMapping("/{flowId}/validate")
    public ResponseEntity<ApiResponse<ValidationResponse>> validate(@PathVariable UUID projectId, @PathVariable UUID flowId, @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(ApiResponse.ok("Flow validation complete", service.validate(projectId, flowId, user)));
    }
}