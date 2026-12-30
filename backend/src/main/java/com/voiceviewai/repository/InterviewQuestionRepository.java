package com.voiceviewai.repository;

import com.voiceviewai.entity.InterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {

    List<InterviewQuestion> findByInterviewIdOrderByQuestionOrderAsc(Long interviewId);

    Optional<InterviewQuestion> findByIdAndInterviewUserId(Long id, Long userId);

    Optional<InterviewQuestion> findByInterviewIdAndQuestionOrder(Long interviewId, Integer questionOrder);
}
