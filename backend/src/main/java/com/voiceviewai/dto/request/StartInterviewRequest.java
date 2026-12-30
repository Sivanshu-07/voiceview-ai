package com.voiceviewai.dto.request;

import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.JobRole;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StartInterviewRequest {

    @NotNull(message = "Target job role is required.")
    private JobRole jobRole;

    @NotNull(message = "Experience level is required.")
    private ExperienceLevel experienceLevel;

    /**
     * Optional resume ID owned by the authenticated user to personalize interview questions.
     */
    private Long resumeId;
}
