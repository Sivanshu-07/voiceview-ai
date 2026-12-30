package com.voiceviewai.repository;

import com.voiceviewai.entity.ResumeAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {

    Optional<ResumeAnalysis> findByResumeId(Long resumeId);

    Optional<ResumeAnalysis> findByResumeIdAndResumeUserId(Long resumeId, Long userId);

    Optional<ResumeAnalysis> findFirstByResumeUserIdOrderByAnalyzedAtDesc(Long userId);
}
