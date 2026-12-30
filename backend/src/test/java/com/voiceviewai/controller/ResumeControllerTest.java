package com.voiceviewai.controller;

import com.voiceviewai.config.CorsConfig;
import com.voiceviewai.config.SecurityConfig;
import com.voiceviewai.dto.response.ResumeResponse;
import com.voiceviewai.security.CustomUserDetailsService;
import com.voiceviewai.security.JwtAccessDeniedHandler;
import com.voiceviewai.security.JwtAuthenticationEntryPoint;
import com.voiceviewai.security.JwtAuthenticationFilter;
import com.voiceviewai.security.JwtTokenProvider;
import com.voiceviewai.service.ResumeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ResumeController.class)
@Import({
        SecurityConfig.class,
        CorsConfig.class,
        JwtAuthenticationFilter.class,
        JwtAuthenticationEntryPoint.class,
        JwtAccessDeniedHandler.class
})
class ResumeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ResumeService resumeService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void listResumesRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/resumes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @WithMockUser(username = "rohan@example.com")
    void uploadResumeReturnsCreatedMetadata() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                "%PDF-1.7 test content".getBytes(StandardCharsets.US_ASCII)
        );

        when(resumeService.uploadResume(any())).thenReturn(
                ResumeResponse.builder()
                        .id(10L)
                        .originalFilename("resume.pdf")
                        .contentType("application/pdf")
                        .fileSizeBytes(21L)
                        .textPreview("Java Developer...")
                        .characterCount(150)
                        .analyzed(false)
                        .createdAt(Instant.now())
                        .updatedAt(Instant.now())
                        .build()
        );

        mockMvc.perform(multipart("/api/resumes").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.originalFilename").value("resume.pdf"));
    }

    @Test
    @WithMockUser(username = "rohan@example.com")
    void listResumesReturnsUserResumes() throws Exception {
        when(resumeService.getMyResumes()).thenReturn(List.of());

        mockMvc.perform(get("/api/resumes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
