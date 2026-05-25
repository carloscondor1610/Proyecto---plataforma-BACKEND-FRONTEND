package com.company.project.controller;

import com.company.project.dto.MvpDtos.*;
import com.company.project.security.CustomUserDetailsService;
import com.company.project.security.JwtAuthenticationFilter;
import com.company.project.security.JwtService;
import com.company.project.security.SecurityConfig;
import com.company.project.service.IntegrationMvpService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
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
@WebMvcTest(IntegrationMvpController.class)
class IntegrationMvpControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private IntegrationMvpService integrationMvpService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private CustomUserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn200WhenSavingGitHubModelsKey() throws Exception {
        UUID projectId = UUID.randomUUID();
        GitHubModelKeyRequest req = new GitHubModelKeyRequest("my-api-key");
        when(integrationMvpService.saveGitHubModelsConfig(any(), any(), any()))
                .thenReturn(new IntegrationResponse("AI", "github-models", "CONNECTED", Instant.now()));

        mockMvc.perform(post("/projects/{projectId}/integrations/github-models/apikey", projectId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.provider").value("github-models"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn200WhenSavingCalendarConfig() throws Exception {
        UUID projectId = UUID.randomUUID();
        IntegrationConfigRequest req = new IntegrationConfigRequest(Map.of("calendarId", "primary"));
        when(integrationMvpService.saveIntegration(any(), any(), any(), any()))
                .thenReturn(new IntegrationResponse("CALENDAR", "calendar", "CONNECTED", Instant.now()));

        mockMvc.perform(post("/projects/{projectId}/integrations/calendar/config", projectId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.provider").value("calendar"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn200WhenListingIntegrations() throws Exception {
        UUID projectId = UUID.randomUUID();
        when(integrationMvpService.list(any(), any())).thenReturn(new ListResponse<>(List.of(), null));

        mockMvc.perform(get("/projects/{projectId}/integrations", projectId))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn200WhenTestingGitHubModels() throws Exception {
        UUID projectId = UUID.randomUUID();
        when(integrationMvpService.testGitHubModels(any(), any()))
                .thenReturn(new GitHubModelTestResponse("github-models", true, 25));

        mockMvc.perform(post("/projects/{projectId}/integrations/github-models/test", projectId).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.ok").value(true));
    }
}
