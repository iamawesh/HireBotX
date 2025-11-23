package com.hirebotx.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import com.hirebotx.entities.JobPlatformIntegration.PlatformName;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "required_skills", columnDefinition = "TEXT")
    private String requiredSkills;

    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level")
    private ExperienceLevel experienceLevel;

    private String location;

    // NEW: Country field for platform selection
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type")
    private EmploymentType employmentType;

    @Column(name = "min_salary")
    private Double minSalary;

    @Column(name = "max_salary")
    private Double maxSalary;

    private String currency;

    @Column(name = "nationality_preference")
    private String nationalityPreference;

    @Column(name = "education_requirements")
    private String educationRequirements;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "selected_platforms", columnDefinition = "TEXT")
    private String selectedPlatforms;

    @Column(name = "auto_platform_selection")
    private Boolean autoPlatformSelection = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User createdBy;

    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<JobApplication> applications = new ArrayList<>();

    @PrePersist
    public void setDefaultValues() {
        if (this.status == null) {
            this.status = JobStatus.DRAFT;
        }
        if (this.currency == null) {
            this.currency = "USD";
        }
        if (this.expiresAt == null && this.getCreatedAt() != null) {
            this.expiresAt = this.getCreatedAt().plusDays(30);
        }
        // Auto-detect country if not set
        if (this.country == null && this.location != null) {
            this.country = detectCountryFromLocation();
        }
    }

    public enum ExperienceLevel {
        ENTRY, JUNIOR, MID_LEVEL, SENIOR, LEAD, PRINCIPAL
    }

    public enum EmploymentType {
        FULL_TIME, PART_TIME, CONTRACT, INTERNSHIP, FREELANCE
    }

    public enum JobStatus {
        DRAFT, ACTIVE, PAUSED, CLOSED, EXPIRED
    }

    // Country detection logic
    private String detectCountryFromLocation() {
        if (this.location == null) return "Global";

        String locationLower = this.location.toLowerCase();

        if (locationLower.contains("india") || locationLower.contains("delhi") ||
                locationLower.contains("mumbai") || locationLower.contains("bangalore") ||
                locationLower.contains("chennai") || locationLower.contains("hyderabad")) {
            return "India";
        } else if (locationLower.contains("malaysia") || locationLower.contains("kuala") ||
                locationLower.contains("penang") || locationLower.contains("johor")) {
            return "Malaysia";
        } else if (locationLower.contains("dubai") || locationLower.contains("uae") ||
                locationLower.contains("abu dhabi") || locationLower.contains("saudi") ||
                locationLower.contains("riyadh") || locationLower.contains("qatar")) {
            return "Middle East";
        } else if (locationLower.contains("usa") || locationLower.contains("united states") ||
                locationLower.contains("new york") || locationLower.contains("california")) {
            return "USA";
        } else if (locationLower.contains("uk") || locationLower.contains("united kingdom") ||
                locationLower.contains("london")) {
            return "UK";
        } else if (locationLower.contains("singapore")) {
            return "Singapore";
        }

        return "Global";
    }

    // Platform helper methods
    public List<JobPlatformIntegration.PlatformName> getSelectedPlatformsList() {
        if (this.selectedPlatforms == null || this.selectedPlatforms.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(this.selectedPlatforms.split(","))
                .map(String::trim)
                .map(JobPlatformIntegration.PlatformName::valueOf)
                .collect(Collectors.toList());
    }

    public void setSelectedPlatformsList(List<PlatformName> platforms) {
        if (platforms == null || platforms.isEmpty()) {
            this.selectedPlatforms = null;
        } else {
            this.selectedPlatforms = platforms.stream()
                    .map(PlatformName::name)
                    .collect(Collectors.joining(","));
        }
    }

    public boolean isActive() {
        return this.status == JobStatus.ACTIVE &&
                (this.expiresAt == null || this.expiresAt.isAfter(LocalDateTime.now()));
    }

    public List<String> getSkillsList() {
        if (this.requiredSkills == null || this.requiredSkills.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return List.of(this.requiredSkills.split("\\s*,\\s*"));
    }
}