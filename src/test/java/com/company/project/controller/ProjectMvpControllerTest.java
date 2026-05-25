package com.company.project.controller;

import com.company.project.dto.MvpDtos.*;
import com.company.project.security.CustomUserDetailsService;
import com.company.project.security.JwtAuthenticationFilter;
import com.company.project.security.JwtService;
import com.company.project.security.SecurityConfig;
import com.company.project.service.ProjectMvpService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@WebMvcTest(ProjectMvpController.class)
class ProjectMvpControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private ProjectMvpService projectMvpService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private CustomUserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn200WhenListingProjects() throws Exception {
        ProjectResponse pr = new ProjectResponse(UUID.randomUUID(), "Proj", "Desc", "ACTIVE", 1, 0, null, null, null, null);
        when(projectMvpService.list(any(), any(), any())).thenReturn(new ListResponse<>(List.of(pr), null));

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn201WhenProjectCreatedSuccessfully() throws Exception {
        CreateProjectRequest req = new CreateProjectRequest("New Project", "Description");
        ProjectResponse pr = new ProjectResponse(UUID.randomUUID(), "New Project", "Description", "ACTIVE", 1, 0, null, null, null, null);
        when(projectMvpService.create(any(), any())).thenReturn(pr);

        mockMvc.perform(post("/projects").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn400WhenProjectNameIsMissing() throws Exception {
        CreateProjectRequest req = new CreateProjectRequest("", "Description");

        mockMvc.perform(post("/projects").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn401WhenUserIsNotAuthenticated() throws Exception {
        mockMvc.perform(get("/projects")).andExpect(status().isUnauthorized());
    }
}
