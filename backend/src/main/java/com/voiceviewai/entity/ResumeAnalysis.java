package com.voiceviewai.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "resume_analyses",
        uniqueConstraints = @UniqueConstraint(name = "uk_resume_analyses_resume_id", columnNames = "resume_id")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "resume")
public class ResumeAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "resume_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_resume_analyses_resume")
    )
    private Resume resume;

    @Column(name = "overall_score", nullable = false)
    private Integer overallScore;

    @Column(name = "technical_skills_json", columnDefinition = "JSON")
    private String technicalSkillsJson;

    @Column(name = "programming_languages_json", columnDefinition = "JSON")
    private String programmingLanguagesJson;

    @Column(name = "frameworks_json", columnDefinition = "JSON")
    private String frameworksJson;

    @Lob
    @Column(name = "projects_summary", columnDefinition = "TEXT")
    private String projectsSummary;

    @Lob
    @Column(name = "education_summary", columnDefinition = "TEXT")
    private String educationSummary;

    @Lob
    @Column(name = "experience_summary", columnDefinition = "TEXT")
    private String experienceSummary;

    @Column(name = "strengths_json", columnDefinition = "JSON")
    private String strengthsJson;

    @Column(name = "weaknesses_json", columnDefinition = "JSON")
    private String weaknessesJson;

    @Column(name = "missing_keywords_json", columnDefinition = "JSON")
    private String missingKeywordsJson;

    @Column(name = "improvement_suggestions_json", columnDefinition = "JSON")
    private String improvementSuggestionsJson;

    @CreationTimestamp
    @Column(name = "analyzed_at", nullable = false, updatable = false)
    private Instant analyzedAt;
}
