package com.voiceviewai.controller;

import com.voiceviewai.config.CorsConfig;
import com.voiceviewai.config.SecurityConfig;
import com.voiceviewai.dto.response.ResumeAnalysisResponse;
import com.voiceviewai.security.CustomUserDetailsService;
import com.voiceviewai.security.JwtAccessDeniedHandler;
import com.voiceviewai.security.JwtAuthenticationEntryPoint;
import com.voiceviewai.security.JwtAuthenticationFilter;
import com.voiceviewai.security.JwtTokenProvider;
import com.voiceviewai.service.ResumeAnalysisService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ResumeAnalysisController.class)
@Import({
        SecurityConfig.class,
        CorsConfig.class,
        JwtAuthenticationFilter.class,
        JwtAuthenticationEntryPoint.class,
        JwtAccessDeniedHandler.class
})
class ResumeAnalysisControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ResumeAnalysisService resumeAnalysisService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void analyzeRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/resumes/5/analyze"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @WithMockUser(username = "rohan@example.com")
    void analyzeReturnsStructuredReport() throws Exception {
        when(resumeAnalysisService.analyzeResume(5L)).thenReturn(
                ResumeAnalysisResponse.builder()
                        .id(1L)
                        .resumeId(5L)
                        .originalFilename("resume.pdf")
                        .overallScore(82)
                        .technicalSkills(List.of("REST APIs", "MySQL"))
                        .programmingLanguages(List.of("Java"))
                        .frameworks(List.of("Spring Boot"))
                        .strengths(List.of("Strong backend stack"))
                        .weaknesses(List.of("Missing cloud deployment details"))
                        .missingKeywords(List.of("Docker"))
                        .improvementSuggestions(List.of("Add quantified outcomes"))
                        .analyzedAt(Instant.now())
                        .build()
        );

        mockMvc.perform(post("/api/resumes/5/analyze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallScore").value(82))
                .andExpect(jsonPath("$.programmingLanguages[0]").value("Java"));
    }

    @Test
    @WithMockUser(username = "rohan@example.com")
    void getAnalysisReturnsReport() throws Exception {
        when(resumeAnalysisService.getResumeAnalysis(5L)).thenReturn(
                ResumeAnalysisResponse.builder()
                        .id(1L)
                        .resumeId(5L)
                        .overallScore(82)
                        .analyzedAt(Instant.now())
                        .build()
        );

        mockMvc.perform(get("/api/resumes/5/analysis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resumeId").value(5));
    }
}
