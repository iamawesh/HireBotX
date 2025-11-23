package com.hirebotx.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "talent_pools")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TalentPool extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ElementCollection
    @CollectionTable(name = "talent_pool_skills", joinColumns = @JoinColumn(name = "talent_pool_id"))
    @Column(name = "skill")
    @Builder.Default
    private List<String> skills = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level")
    private ExperienceLevel experienceLevel;

    private String location;

    private String country;

    @Column(name = "min_match_score")
    private Double minMatchScore = 80.0;

    @Column(name = "max_candidates")
    private Integer maxCandidates = 100;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "auto_refresh")
    private Boolean autoRefresh = true;

    @Column(name = "candidate_count")
    private Integer candidateCount = 0;

    @Enumerated(EnumType.STRING)
    private TalentPoolStatus status;

    @OneToMany(mappedBy = "talentPool", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<TalentPoolCandidate> candidates = new ArrayList<>();

    public enum TalentPoolStatus {
        ACTIVE, PAUSED, DRAFT, ARCHIVED
    }

    public enum ExperienceLevel {
        ENTRY, JUNIOR, MID_LEVEL, SENIOR, LEAD, PRINCIPAL, ANY
    }

    // Helper method to get skills as comma-separated string
    public String getSkillsString() {
        return String.join(",", skills);
    }

    // Helper method to set skills from comma-separated string
    public void setSkillsFromString(String skillsString) {
        if (skillsString == null || skillsString.trim().isEmpty()) {
            this.skills = new ArrayList<>();
        } else {
            this.skills = List.of(skillsString.split("\\s*,\\s*"));
        }
    }
}
