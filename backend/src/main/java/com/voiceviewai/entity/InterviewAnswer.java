package com.voiceviewai.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "interview_answers",
        uniqueConstraints = @UniqueConstraint(name = "uk_answers_question_id", columnNames = "question_id")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "question")
public class InterviewAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "question_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_answers_question")
    )
    private InterviewQuestion question;

    @Column(name = "audio_original_filename", length = 255)
    private String audioOriginalFilename;

    @Column(name = "audio_duration_seconds")
    private Double audioDurationSeconds;

    @Lob
    @Column(name = "transcribed_text", nullable = false, columnDefinition = "LONGTEXT")
    private String transcribedText;

    @Column(name = "technical_accuracy_score")
    private Integer technicalAccuracyScore;

    @Column(name = "relevance_score")
    private Integer relevanceScore;

    @Column(name = "completeness_score")
    private Integer completenessScore;

    @Column(name = "clarity_score")
    private Integer clarityScore;

    @Column(name = "topic_understanding_score")
    private Integer topicUnderstandingScore;

    @Column(name = "question_score")
    private Integer questionScore;

    @Lob
    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    @CreationTimestamp
    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;

    @Column(name = "evaluated_at")
    private Instant evaluatedAt;
}
