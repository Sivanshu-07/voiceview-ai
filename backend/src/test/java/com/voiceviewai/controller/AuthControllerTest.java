package com.voiceviewai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voiceviewai.config.CorsConfig;
import com.voiceviewai.config.SecurityConfig;
import com.voiceviewai.dto.request.LoginRequest;
import com.voiceviewai.dto.request.RegisterRequest;
import com.voiceviewai.dto.response.AuthResponse;
import com.voiceviewai.dto.response.UserProfileResponse;
import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.JobRole;
import com.voiceviewai.entity.enums.Role;
import com.voiceviewai.security.CustomUserDetailsService;
import com.voiceviewai.security.JwtAccessDeniedHandler;
import com.voiceviewai.security.JwtAuthenticationEntryPoint;
import com.voiceviewai.security.JwtAuthenticationFilter;
import com.voiceviewai.security.JwtTokenProvider;
import com.voiceviewai.service.AuthService;
import com.voiceviewai.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AuthController.class, UserController.class})
@Import({
        SecurityConfig.class,
        CorsConfig.class,
        JwtAuthenticationFilter.class,
        JwtAuthenticationEntryPoint.class,
        JwtAccessDeniedHandler.class
})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void registerReturnsCreatedAuthResponse() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Rohan Verma");
        request.setEmail("rohan@example.com");
        request.setPassword("StrongPass123");
        request.setTargetRole(JobRole.JAVA_DEVELOPER);
        request.setExperienceLevel(ExperienceLevel.FRESHER);

        AuthResponse mockResponse = AuthResponse.builder()
                .accessToken("mock-token")
                .expiresInMs(86_400_000L)
                .user(UserProfileResponse.builder()
                        .id(1L)
                        .fullName("Rohan Verma")
                        .email("rohan@example.com")
                        .role(Role.USER)
                        .targetRole(JobRole.JAVA_DEVELOPER)
                        .experienceLevel(ExperienceLevel.FRESHER)
                        .build())
                .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("rohan@example.com"));
    }

    @Test
    void registerRejectsInvalidPayload() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("A");
        request.setEmail("not-an-email");
        request.setPassword("short");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void loginReturnsOkAuthResponse() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("rohan@example.com");
        request.setPassword("StrongPass123");

        when(authService.login(any(LoginRequest.class))).thenReturn(
                AuthResponse.builder()
                        .accessToken("mock-token")
                        .expiresInMs(86_400_000L)
                        .build()
        );

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void profileEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }
}
