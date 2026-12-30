package com.voiceviewai.dto.request;

import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.JobRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProfileRequest {

    @NotBlank(message = "Full name is required.")
    @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters.")
    private String fullName;

    private JobRole targetRole;

    private ExperienceLevel experienceLevel;

    @Size(max = 500, message = "Bio must not exceed 500 characters.")
    private String bio;
}
