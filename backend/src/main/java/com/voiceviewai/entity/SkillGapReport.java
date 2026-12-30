package com.voiceviewai.entity;

import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.JobRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "skill_gap_reports",
        indexes = {
                @Index(name = "idx_skill_gap_user_id", columnList = "user_id"),
                @Index(name = "idx_skill_gap_resume_id", columnList = "resume_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"user", "resume"})
public class SkillGapReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_skill_gap_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_id", nullable = false, foreignKey = @ForeignKey(name = "fk_skill_gap_resume"))
    private Resume resume;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_job_role", nullable = false, length = 40)
    private JobRole targetJobRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level", nullable = false, length = 30)
    private ExperienceLevel experienceLevel;

    @Column(name = "match_percentage")
    private Integer matchPercentage;

    @Column(name = "existing_skills_json", columnDefinition = "JSON")
    private String existingSkillsJson;

    @Column(name = "missing_skills_json", columnDefinition = "JSON")
    private String missingSkillsJson;

    @Column(name = "skills_to_improve_json", columnDefinition = "JSON")
    private String skillsToImproveJson;

    @Column(name = "recommended_technologies_json", columnDefinition = "JSON")
    private String recommendedTechnologiesJson;

    @Column(name = "learning_roadmap_json", columnDefinition = "JSON")
    private String learningRoadmapJson;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
