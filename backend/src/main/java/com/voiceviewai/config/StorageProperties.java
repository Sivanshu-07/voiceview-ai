package com.voiceviewai.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    private String resumeUploadDir = "./uploads/resumes";

    private long maxResumeSizeBytes = 5_242_880L; // 5 MB

    private long maxAudioSizeBytes = 26_214_400L; // 25 MB
}
