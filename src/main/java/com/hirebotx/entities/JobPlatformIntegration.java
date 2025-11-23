package com.hirebotx.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "job_platform_integrations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPlatformIntegration extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform_name", nullable = false)
    private PlatformName platformName;

    @Column(name = "platform_job_id")
    private String platformJobId;

    @Column(name = "platform_job_url")
    private String platformJobUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IntegrationStatus status;

    @Column(name = "last_sync_at")
    private LocalDateTime lastSyncAt;

    @Column(name = "applications_count")
    private Integer applicationsCount;

    @Column(name = "views_count")
    private Integer viewsCount;

    @Column(name = "api_credentials", columnDefinition = "TEXT")
    private String apiCredentials;

    @Column(name = "sync_enabled")
    private Boolean syncEnabled = true;

    @ElementCollection
    @CollectionTable(name = "platform_metrics", joinColumns = @JoinColumn(name = "integration_id"))
    @MapKeyColumn(name = "metric_name")
    @Column(name = "metric_value")
    @Builder.Default
    private Map<String, String> platformMetrics = new HashMap<>();

    @PrePersist
    public void setDefaultValues() {
        if (this.status == null) {
            this.status = IntegrationStatus.ACTIVE;
        }
    }

    // PLATFORM NAME ENUM - ADD THIS INSIDE THE CLASS
    public enum PlatformName {
        // Global Platforms
        LINKEDIN,
        INDEED,
        GLASSDOOR,

        // India Platforms
        NAUKRI,
        FOUNDIT,

        // Malaysia Platforms
        JOBSTREET,
        RICE_BOWL,
        INDEED_MALAYSIA,

        // Middle East Platforms
        BAYT,
        GULFTALENT,
        NAUKRIGULF,
        LAYD,

        // USA Platforms
        DICE,
        CAREER_BUILDER,
        ZIP_RECRUITER,

        // Specialized Platforms
        ANGEL_LIST,
        WE_WORK_REMOTELY,
        MBA_EXCHANGE
    }

    public enum IntegrationStatus {
        ACTIVE,
        PAUSED,
        FAILED,
        DELETED,
        SYNCING
    }

    // Helper methods
    public boolean isActive() {
        return this.status == IntegrationStatus.ACTIVE &&
                this.syncEnabled != null && this.syncEnabled;
    }

    public void markSynced() {
        this.lastSyncAt = LocalDateTime.now();
    }

    public void markFailed() {
        this.status = IntegrationStatus.FAILED;
    }
}