package com.voiceviewai.repository;

import com.voiceviewai.entity.InterviewAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewAnswerRepository extends JpaRepository<InterviewAnswer, Long> {

    Optional<InterviewAnswer> findByQuestionId(Long questionId);

    List<InterviewAnswer> findByQuestionInterviewIdOrderByQuestionQuestionOrderAsc(Long interviewId);

    long countByQuestionInterviewId(Long interviewId);
}
