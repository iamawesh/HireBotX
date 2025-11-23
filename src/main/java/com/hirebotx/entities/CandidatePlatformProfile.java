package com.hirebotx.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "candidate_platform_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidatePlatformProfile extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform_name", nullable = false)
    private JobPlatformIntegration.PlatformName platformName;

    @Column(name = "platform_profile_id", unique = true)
    private String platformProfileId; // LinkedIn profile ID, etc.

    @Column(name = "platform_profile_url")
    private String platformProfileUrl;

    @Column(name = "profile_headline")
    private String profileHeadline;

    @Column(name = "current_company")
    private String currentCompany;

    @Column(name = "current_position")
    private String currentPosition;

    @Column(name = "location")
    private String location;

    @Column(name = "profile_picture_url")
    private String profilePictureUrl;

    @Column(name = "connections_count")
    private Integer connectionsCount;

    @Column(name = "last_updated_on_platform")
    private LocalDateTime lastUpdatedOnPlatform;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "api_access_token", columnDefinition = "TEXT")
    private String apiAccessToken; // Encrypted

    @Column(name = "api_token_expires_at")
    private LocalDateTime apiTokenExpiresAt;

    @Enumerated(EnumType.STRING)
    private ProfileSource source;

    @PrePersist
    public void setDefaultValues() {
        if (this.source == null) {
            this.source = ProfileSource.AI_SCRAPED;
        }
    }

    public enum ProfileSource {
        AI_SCRAPED,
        MANUAL_ADD,
        CANDIDATE_PROVIDED,
        API_INTEGRATION
    }

    // Helper methods
    public boolean isTokenValid() {
        return this.apiAccessToken != null &&
                (this.apiTokenExpiresAt == null ||
                        this.apiTokenExpiresAt.isAfter(LocalDateTime.now()));
    }

    public boolean isRecentlyUpdated() {
        return this.lastUpdatedOnPlatform != null &&
                this.lastUpdatedOnPlatform.isAfter(LocalDateTime.now().minusMonths(3));
    }
}