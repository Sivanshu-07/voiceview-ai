package com.voiceviewai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voiceviewai.config.CorsConfig;
import com.voiceviewai.config.SecurityConfig;
import com.voiceviewai.dto.request.SkillGapRequest;
import com.voiceviewai.dto.response.DashboardSummaryResponse;
import com.voiceviewai.dto.response.SkillGapReportResponse;
import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.JobRole;
import com.voiceviewai.security.CustomUserDetailsService;
import com.voiceviewai.security.JwtAccessDeniedHandler;
import com.voiceviewai.security.JwtAuthenticationEntryPoint;
import com.voiceviewai.security.JwtAuthenticationFilter;
import com.voiceviewai.security.JwtTokenProvider;
import com.voiceviewai.service.DashboardService;
import com.voiceviewai.service.SkillGapService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({DashboardController.class, SkillGapController.class})
@Import({
        SecurityConfig.class,
        CorsConfig.class,
        JwtAuthenticationFilter.class,
        JwtAuthenticationEntryPoint.class,
        JwtAccessDeniedHandler.class
})
class DashboardAndSkillGapControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DashboardService dashboardService;

    @MockBean
    private SkillGapService skillGapService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void dashboardRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "rohan@example.com")
    void dashboardSummaryReturnsMetrics() throws Exception {
        when(dashboardService.getDashboardSummary()).thenReturn(
                DashboardSummaryResponse.builder()
                        .totalCompletedInterviews(3)
                        .averageInterviewScore(78.5)
                        .latestInterviewScore(82)
                        .latestResumeScore(80)
                        .recentInterviews(List.of())
                        .skillImprovementSuggestions(List.of("Docker", "JUnit 5"))
                        .build()
        );

        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCompletedInterviews").value(3))
                .andExpect(jsonPath("$.averageInterviewScore").value(78.5));
    }

    @Test
    @WithMockUser(username = "rohan@example.com")
    void generateSkillGapReturnsCreatedReport() throws Exception {
        SkillGapRequest request = new SkillGapRequest();
        request.setResumeId(2L);
        request.setTargetJobRole(JobRole.JAVA_DEVELOPER);
        request.setExperienceLevel(ExperienceLevel.FRESHER);

        when(skillGapService.generateReport(any(SkillGapRequest.class))).thenReturn(
                SkillGapReportResponse.builder()
                        .id(4L)
                        .resumeId(2L)
                        .targetJobRole(JobRole.JAVA_DEVELOPER)
                        .targetJobRoleLabel("Java Developer")
                        .experienceLevel(ExperienceLevel.FRESHER)
                        .experienceLevelLabel("Fresher")
                        .matchPercentage(72)
                        .existingSkills(List.of("Java", "SQL"))
                        .missingSkills(List.of("Docker"))
                        .learningRoadmap(List.of("Week 1: Learn Docker fundamentals"))
                        .createdAt(Instant.now())
                        .build()
        );

        mockMvc.perform(post("/api/skill-gaps")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matchPercentage").value(72));
    }
}
