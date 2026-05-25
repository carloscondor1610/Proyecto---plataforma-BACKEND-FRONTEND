package com.company.project.controller;

import com.company.project.domain.Role;
import com.company.project.dto.AuthResponse;
import com.company.project.dto.LoginRequest;
import com.company.project.dto.RegisterRequest;
import com.company.project.security.CustomUserDetailsService;
import com.company.project.security.JwtAuthenticationFilter;
import com.company.project.security.JwtService;
import com.company.project.security.SecurityConfig;
import com.company.project.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private AuthService authService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private CustomUserDetailsService userDetailsService;

    private AuthResponse mockAuthResponse() {
        return new AuthResponse(UUID.randomUUID(), "John Doe", "johndoe@gmail.com",
                Set.of(Role.USER), "access-token", "refresh-token", "Bearer", 900L);
    }

    @Test
    void shouldReturn201WhenRegistrationIsSuccessful() throws Exception {
        RegisterRequest request = new RegisterRequest("John Doe", "johndoe@gmail.com", "password123");
        when(authService.register(any())).thenReturn(mockAuthResponse());

        mockMvc.perform(post("/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.email").value("johndoe@gmail.com"));
    }

    @Test
    void shouldReturn400WhenRegisterRequestHasInvalidEmail() throws Exception {
        RegisterRequest request = new RegisterRequest("John", "invalid-email", "password123");

        mockMvc.perform(post("/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn200WhenLoginIsSuccessful() throws Exception {
        LoginRequest request = new LoginRequest("johndoe@gmail.com", "password123");
        when(authService.login(any())).thenReturn(mockAuthResponse());

        mockMvc.perform(post("/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("access-token"));
    }

    @Test
    void shouldReturn400WhenLoginRequestBodyIsMissing() throws Exception {
        mockMvc.perform(post("/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
}