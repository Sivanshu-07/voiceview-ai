package com.voiceviewai.repository;

import com.voiceviewai.entity.Interview;
import com.voiceviewai.entity.enums.InterviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    List<Interview> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Interview> findByIdAndUserId(Long id, Long userId);

    long countByUserIdAndStatus(Long userId, InterviewStatus status);

    Optional<Interview> findFirstByUserIdAndStatusOrderByCompletedAtDesc(Long userId, InterviewStatus status);

    @Query("SELECT AVG(i.overallScore) FROM Interview i WHERE i.user.id = :userId AND i.status = :status AND i.overallScore IS NOT NULL")
    Double findAverageScoreByUserIdAndStatus(@Param("userId") Long userId, @Param("status") InterviewStatus status);
}
