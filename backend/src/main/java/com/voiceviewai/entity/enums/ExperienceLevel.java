package com.voiceviewai.entity.enums;

public enum ExperienceLevel {
    FRESHER("Fresher"),
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate");

    private final String displayName;

    ExperienceLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
