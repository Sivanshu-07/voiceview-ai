package com.voiceviewai.dto.response;

import com.voiceviewai.entity.User;
import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.JobRole;
import com.voiceviewai.entity.enums.Role;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class UserProfileResponse {

    private final Long id;
    private final String fullName;
    private final String email;
    private final Role role;
    private final JobRole targetRole;
    private final ExperienceLevel experienceLevel;
    private final String bio;
    private final Instant createdAt;
    private final Instant updatedAt;

    public static UserProfileResponse fromEntity(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .targetRole(user.getTargetRole())
                .experienceLevel(user.getExperienceLevel())
                .bio(user.getBio())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
