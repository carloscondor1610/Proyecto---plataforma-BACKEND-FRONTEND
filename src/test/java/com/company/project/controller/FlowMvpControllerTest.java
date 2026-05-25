package com.company.project.controller;

import com.company.project.dto.MvpDtos.*;
import com.company.project.security.CustomUserDetailsService;
import com.company.project.security.JwtAuthenticationFilter;
import com.company.project.security.JwtService;
import com.company.project.security.SecurityConfig;
import com.company.project.service.FlowMvpService;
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
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@WebMvcTest(FlowMvpController.class)
class FlowMvpControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private FlowMvpService flowMvpService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private CustomUserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn200WhenListingFlows() throws Exception {
        UUID projectId = UUID.randomUUID();
        FlowSummaryResponse flow = new FlowSummaryResponse(UUID.randomUUID(), "Flow 1", Instant.now());
        when(flowMvpService.list(any(), any())).thenReturn(new ListResponse<>(List.of(flow), null));

        mockMvc.perform(get("/projects/{projectId}/flows", projectId))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn201WhenFlowCreatedSuccessfully() throws Exception {
        UUID projectId = UUID.randomUUID();
        CreateFlowRequest req = new CreateFlowRequest("My Flow");
        FlowSummaryResponse flow = new FlowSummaryResponse(UUID.randomUUID(), "My Flow", Instant.now());
        when(flowMvpService.create(any(), any(), any())).thenReturn(flow);

        mockMvc.perform(post("/projects/{projectId}/flows", projectId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn200WhenValidatingFlow() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID flowId = UUID.randomUUID();
        when(flowMvpService.validate(any(), any(), any())).thenReturn(new ValidationResponse(true, List.of()));

        mockMvc.perform(post("/projects/{projectId}/flows/{flowId}/validate", projectId, flowId).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.valid").value(true));
    }
}
