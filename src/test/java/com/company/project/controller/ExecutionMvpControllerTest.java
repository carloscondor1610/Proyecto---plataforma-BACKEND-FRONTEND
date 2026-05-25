package com.company.project.controller;

import com.company.project.dto.MvpDtos.*;
import com.company.project.security.CustomUserDetailsService;
import com.company.project.security.JwtAuthenticationFilter;
import com.company.project.security.JwtService;
import com.company.project.security.SecurityConfig;
import com.company.project.service.ExecutionMvpService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@WebMvcTest(ExecutionMvpController.class)
class ExecutionMvpControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private ExecutionMvpService executionMvpService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private CustomUserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn202WhenSimulationStarted() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID flowId = UUID.randomUUID();
        SimulateRequest req = new SimulateRequest(Map.of("message", "hello"));
        SimulateResponse resp = new SimulateResponse(UUID.randomUUID(), "SIMULATION", "SUCCESS", Instant.now());
        when(executionMvpService.simulate(any(), any(), any(), any())).thenReturn(resp);

        mockMvc.perform(post("/projects/{projectId}/flows/{flowId}/simulate", projectId, flowId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isAccepted());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn200WhenListingExecutions() throws Exception {
        UUID projectId = UUID.randomUUID();
        when(executionMvpService.list(any(), any())).thenReturn(new ListResponse<>(List.of(), null));

        mockMvc.perform(get("/projects/{projectId}/executions", projectId))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn200WhenGettingExecutionDetail() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID executionId = UUID.randomUUID();
        ExecutionDetailResponse detail = new ExecutionDetailResponse(executionId, projectId, UUID.randomUUID(), "SUCCESS", "SIMULATION", Map.of(), Instant.now(), Instant.now());
        when(executionMvpService.detail(any(), any(), any())).thenReturn(detail);

        mockMvc.perform(get("/projects/{projectId}/executions/{executionId}", projectId, executionId))
                .andExpect(status().isOk());
    }
}