package com.company.project.controller;

import com.company.project.api.ApiResponse;
import com.company.project.dto.MvpDtos.*;
import com.company.project.service.ExecutionMvpService;
import com.company.project.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import org.springframework.security.access.prepost.PreAuthorize;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/projects/{projectId}")
@PreAuthorize("hasRole('USER')")
public class ExecutionMvpController {
    private final ExecutionMvpService service;

    @PostMapping("/flows/{flowId}/simulate")
    public ResponseEntity<ApiResponse<SimulateResponse>> simulate(@PathVariable UUID projectId, @PathVariable UUID flowId, @AuthenticationPrincipal AuthenticatedUser user, @RequestBody SimulateRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Simulation started", service.simulate(projectId, flowId, user, request)));
    }

    @GetMapping("/executions")
    public ResponseEntity<ApiResponse<ListResponse<ExecutionResponse>>> list(@PathVariable UUID projectId, @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(ApiResponse.ok("Executions retrieved", service.list(projectId, user)));
    }

    @GetMapping("/executions/{executionId}")
    public ResponseEntity<ApiResponse<ExecutionDetailResponse>> detail(@PathVariable UUID projectId, @PathVariable UUID executionId, @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(ApiResponse.ok("Execution detail retrieved", service.detail(projectId, executionId, user)));
    }

    @GetMapping("/executions/{executionId}/steps")
    public ResponseEntity<ApiResponse<ListResponse<StepResponse>>> steps(@PathVariable UUID projectId, @PathVariable UUID executionId, @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(ApiResponse.ok("Execution steps retrieved", service.steps(projectId, executionId, user)));
    }

    @GetMapping(value = "/executions/{executionId}/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter events(@PathVariable UUID projectId, @PathVariable UUID executionId, @AuthenticationPrincipal AuthenticatedUser user) {
        return service.events(projectId, executionId, user);
    }

}