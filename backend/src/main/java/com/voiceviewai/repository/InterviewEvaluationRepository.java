package com.voiceviewai.repository;

import com.voiceviewai.entity.InterviewEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InterviewEvaluationRepository extends JpaRepository<InterviewEvaluation, Long> {

    Optional<InterviewEvaluation> findByInterviewId(Long interviewId);

    Optional<InterviewEvaluation> findByInterviewIdAndInterviewUserId(Long interviewId, Long userId);
}
