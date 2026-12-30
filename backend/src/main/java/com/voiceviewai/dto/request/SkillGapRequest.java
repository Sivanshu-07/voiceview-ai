package com.voiceviewai.dto.request;

import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.JobRole;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SkillGapRequest {

    @NotNull(message = "Resume ID is required.")
    private Long resumeId;

    @NotNull(message = "Target job role is required.")
    private JobRole targetJobRole;

    @NotNull(message = "Experience level is required.")
    private ExperienceLevel experienceLevel;
}
