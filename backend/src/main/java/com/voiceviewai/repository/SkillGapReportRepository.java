package com.voiceviewai.repository;

import com.voiceviewai.entity.SkillGapReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillGapReportRepository extends JpaRepository<SkillGapReport, Long> {

    List<SkillGapReport> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<SkillGapReport> findByIdAndUserId(Long id, Long userId);

    Optional<SkillGapReport> findFirstByUserIdOrderByCreatedAtDesc(Long userId);
}
