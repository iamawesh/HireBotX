package com.hirebotx.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "candidates", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Candidate extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Email
    @NotBlank
    @Column(unique = true, nullable = false)
    private String email;

    private String phone;

    private String location;

    // NEW: Add country field for better filtering
    private String country;

    private String nationality;

    @Column(columnDefinition = "TEXT")
    private String skills;

    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level")
    private ExperienceLevel experienceLevel;

    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;

    @Column(name = "current_company")
    private String currentCompany;

    @Column(name = "current_position")
    private String currentPosition;

    @Column(name = "expected_salary")
    private Double expectedSalary;

    @Column(name = "notice_period_days")
    private Integer noticePeriodDays;

    @Column(name = "resume_file_path")
    private String resumeFilePath;

    @Column(name = "resume_original_name")
    private String resumeOriginalName;

    @Column(name = "resume_text", columnDefinition = "TEXT")
    private String resumeText;

    @Enumerated(EnumType.STRING)
    @Column(name = "candidate_source")
    private CandidateSource source;

    @Enumerated(EnumType.STRING)
    private CandidateStatus status;

    // Relationships
    @OneToMany(mappedBy = "candidate", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<JobApplication> applications = new ArrayList<>();

    @OneToMany(mappedBy = "candidate", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CandidatePlatformProfile> platformProfiles = new ArrayList<>();

    @OneToMany(mappedBy = "candidate", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<TalentPoolCandidate> talentPoolMemberships = new ArrayList<>();

    @PrePersist
    public void setDefaultValues() {
        if (this.source == null) {
            this.source = CandidateSource.AI_SEARCH;
        }
        if (this.status == null) {
            this.status = CandidateStatus.AVAILABLE;
        }
        // Auto-detect country from location if not set
        if (this.country == null && this.location != null) {
            this.country = detectCountryFromLocation();
        }
    }

    public enum ExperienceLevel {
        FRESHER, JUNIOR, MID_LEVEL, SENIOR, LEAD, PRINCIPAL
    }

    public enum CandidateSource {
        AI_SEARCH, MANUAL_UPLOAD, REFERRAL, DIRECT_APPLICATION, JOB_PORTAL
    }

    public enum CandidateStatus {
        AVAILABLE,          // Available for opportunities
        CONTACTED,          // Contacted by AI/system
        RESPONDED,          // Responded to contact
        INTERESTED,         // NEW: Expressed interest in opportunity
        NOT_INTERESTED,     // NEW: Declined opportunity
        INTERVIEWING,       // In interview process
        OFFERED,            // Job offer made
        HIRED,              // Candidate hired
        ARCHIVED            // Archived/inactive
    }

    // Country detection logic (same as Job entity)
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

    // Helper methods
    public String getFullName() {
        return firstName + (lastName != null ? " " + lastName : "");
    }

    public List<String> getSkillsList() {
        if (this.skills == null || this.skills.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return List.of(this.skills.split("\\s*,\\s*"));
    }

    public boolean hasResume() {
        return this.resumeFilePath != null && !this.resumeFilePath.trim().isEmpty();
    }

    public boolean isAvailable() {
        return this.status == CandidateStatus.AVAILABLE ||
                this.status == CandidateStatus.CONTACTED;
    }

    // NEW: Country-specific helper methods
    public boolean isFromCountry(String targetCountry) {
        return this.country != null && this.country.equalsIgnoreCase(targetCountry);
    }

    public boolean isFromRegion(String region) {
        if (this.country == null) return false;

        switch (region.toLowerCase()) {
            case "asia":
                return this.country.equals("India") || this.country.equals("Malaysia") ||
                        this.country.equals("Singapore");
            case "middle east":
                return this.country.equals("Middle East");
            case "europe":
                return this.country.equals("UK");
            case "americas":
                return this.country.equals("USA");
            default:
                return false;
        }
    }
}