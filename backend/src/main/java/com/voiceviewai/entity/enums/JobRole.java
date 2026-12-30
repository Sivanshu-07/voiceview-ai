package com.voiceviewai.entity.enums;

public enum JobRole {
    JAVA_DEVELOPER("Java Developer"),
    BACKEND_DEVELOPER("Backend Developer"),
    SOFTWARE_ENGINEER("Software Engineer"),
    FULL_STACK_DEVELOPER("Full Stack Developer"),
    PYTHON_DEVELOPER("Python Developer"),
    DATA_ANALYST("Data Analyst");

    private final String displayName;

    JobRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
