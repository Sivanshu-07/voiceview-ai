package com.voiceviewai.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "interview_evaluations",
        uniqueConstraints = @UniqueConstraint(name = "uk_evaluations_interview_id", columnNames = "interview_id")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "interview")
public class InterviewEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "interview_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_evaluations_interview")
    )
    private Interview interview;

    @Column(name = "overall_score", nullable = false)
    private Integer overallScore;

    @Lob
    @Column(name = "technical_knowledge_assessment", columnDefinition = "TEXT")
    private String technicalKnowledgeAssessment;

    @Lob
    @Column(name = "answer_quality_summary", columnDefinition = "TEXT")
    private String answerQualitySummary;

    @Column(name = "strengths_json", columnDefinition = "JSON")
    private String strengthsJson;

    @Column(name = "weaknesses_json", columnDefinition = "JSON")
    private String weaknessesJson;

    @Column(name = "areas_for_improvement_json", columnDefinition = "JSON")
    private String areasForImprovementJson;

    @Column(name = "recommended_topics_json", columnDefinition = "JSON")
    private String recommendedTopicsJson;

    @Column(name = "personalized_suggestions_json", columnDefinition = "JSON")
    private String personalizedSuggestionsJson;

    @Lob
    @Column(name = "overall_summary", columnDefinition = "TEXT")
    private String overallSummary;

    @CreationTimestamp
    @Column(name = "evaluated_at", nullable = false, updatable = false)
    private Instant evaluatedAt;
}
