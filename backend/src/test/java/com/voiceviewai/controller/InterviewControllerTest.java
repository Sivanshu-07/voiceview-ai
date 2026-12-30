package com.voiceviewai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voiceviewai.config.CorsConfig;
import com.voiceviewai.config.SecurityConfig;
import com.voiceviewai.dto.request.StartInterviewRequest;
import com.voiceviewai.dto.response.InterviewAnswerResponse;
import com.voiceviewai.dto.response.InterviewDetailResponse;
import com.voiceviewai.dto.response.InterviewOptionsResponse;
import com.voiceviewai.dto.response.InterviewQuestionResponse;
import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.InterviewStatus;
import com.voiceviewai.entity.enums.JobRole;
import com.voiceviewai.security.CustomUserDetailsService;
import com.voiceviewai.security.JwtAccessDeniedHandler;
import com.voiceviewai.security.JwtAuthenticationEntryPoint;
import com.voiceviewai.security.JwtAuthenticationFilter;
import com.voiceviewai.security.JwtTokenProvider;
import com.voiceviewai.service.InterviewAnswerService;
import com.voiceviewai.service.InterviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InterviewController.class)
@Import({
        SecurityConfig.class,
        CorsConfig.class,
        JwtAuthenticationFilter.class,
        JwtAuthenticationEntryPoint.class,
        JwtAccessDeniedHandler.class
})
class InterviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private InterviewService interviewService;

    @MockBean
    private InterviewAnswerService interviewAnswerService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void optionsRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/interviews/options"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "rohan@example.com")
    void optionsReturnsRolesAndExperienceLevels() throws Exception {
        when(interviewService.getInterviewOptions()).thenReturn(
                InterviewOptionsResponse.builder()
                        .jobRoles(List.of(
                                InterviewOptionsResponse.OptionItem.builder()
                                        .value("JAVA_DEVELOPER")
                                        .label("Java Developer")
                                        .build()
                        ))
                        .experienceLevels(List.of(
                                InterviewOptionsResponse.OptionItem.builder()
                                        .value("FRESHER")
                                        .label("Fresher")
                                        .build()
                        ))
                        .build()
        );

        mockMvc.perform(get("/api/interviews/options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobRoles[0].value").value("JAVA_DEVELOPER"))
                .andExpect(jsonPath("$.experienceLevels[0].value").value("FRESHER"));
    }

    @Test
    @WithMockUser(username = "rohan@example.com")
    void startInterviewReturnsCreatedWithQuestions() throws Exception {
        StartInterviewRequest request = new StartInterviewRequest();
        request.setJobRole(JobRole.BACKEND_DEVELOPER);
        request.setExperienceLevel(ExperienceLevel.BEGINNER);

        when(interviewService.startInterview(any(StartInterviewRequest.class))).thenReturn(
                InterviewDetailResponse.builder()
                        .id(9L)
                        .jobRole(JobRole.BACKEND_DEVELOPER)
                        .jobRoleLabel("Backend Developer")
                        .experienceLevel(ExperienceLevel.BEGINNER)
                        .experienceLevelLabel("Beginner")
                        .status(InterviewStatus.IN_PROGRESS)
                        .totalQuestions(1)
                        .createdAt(Instant.now())
                        .questions(List.of(
                                InterviewQuestionResponse.builder()
                                        .id(101L)
                                        .questionOrder(1)
                                        .questionText("Explain connection pooling.")
                                        .topic("Databases")
                                        .difficulty("Beginner")
                                        .answered(false)
                                        .build()
                        ))
                        .build()
        );

        mockMvc.perform(post("/api/interviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.questions[0].questionOrder").value(1));
    }

    @Test
    @WithMockUser(username = "rohan@example.com")
    void submitAudioAnswerReturnsTranscriptAndScore() throws Exception {
        MockMultipartFile audio = new MockMultipartFile(
                "audio",
                "answer.webm",
                "audio/webm",
                new byte[]{1, 2, 3, 4}
        );

        when(interviewAnswerService.submitAudioAnswer(eq(9L), eq(101L), any(), any()))
                .thenReturn(InterviewAnswerResponse.builder()
                        .id(55L)
                        .questionId(101L)
                        .transcribedText("Connection pooling reuses database connections.")
                        .questionScore(85)
                        .feedback("Clear and accurate answer.")
                        .build());

        mockMvc.perform(multipart("/api/interviews/9/questions/101/answer").file(audio))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionScore").value(85))
                .andExpect(jsonPath("$.transcribedText").value("Connection pooling reuses database connections."));
    }
}
