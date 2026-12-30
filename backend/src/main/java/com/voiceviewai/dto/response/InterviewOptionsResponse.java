package com.voiceviewai.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class InterviewOptionsResponse {

    private final List<OptionItem> jobRoles;
    private final List<OptionItem> experienceLevels;

    @Getter
    @Builder
    public static class OptionItem {
        private final String value;
        private final String label;
    }
}
