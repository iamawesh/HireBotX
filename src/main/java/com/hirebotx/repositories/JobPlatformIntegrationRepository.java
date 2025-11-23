package com.hirebotx.repositories;

import com.hirebotx.entities.JobPlatformIntegration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobPlatformIntegrationRepository extends JpaRepository<JobPlatformIntegration, Long> {

    // Find integration by job and platform
    Optional<JobPlatformIntegration> findByJobIdAndPlatformName(Long jobId, JobPlatformIntegration.PlatformName platformName);

    // Find all integrations for a job
    List<JobPlatformIntegration> findByJobId(Long jobId);

    // Find integrations by platform
    List<JobPlatformIntegration> findByPlatformName(JobPlatformIntegration.PlatformName platformName);

    // Find active integrations (for syncing)
    @Query("SELECT jpi FROM JobPlatformIntegration jpi WHERE " +
            "jpi.status = 'ACTIVE' AND jpi.syncEnabled = true")
    List<JobPlatformIntegration> findActiveIntegrations();

    // Find integrations that need syncing (not synced recently)
    @Query("SELECT jpi FROM JobPlatformIntegration jpi WHERE " +
            "jpi.status = 'ACTIVE' AND jpi.syncEnabled = true " +
            "AND (jpi.lastSyncAt IS NULL OR jpi.lastSyncAt < :cutoffTime)")
    List<JobPlatformIntegration> findIntegrationsNeedingSync(@Param("cutoffTime") LocalDateTime cutoffTime);

    // Find integrations by status
    List<JobPlatformIntegration> findByStatus(JobPlatformIntegration.IntegrationStatus status);

    // Count integrations by platform
    @Query("SELECT jpi.platformName, COUNT(jpi) FROM JobPlatformIntegration jpi GROUP BY jpi.platformName")
    List<Object[]> countIntegrationsByPlatform();

    // Find integrations with platform job ID
    Optional<JobPlatformIntegration> findByPlatformJobId(String platformJobId);

    // Find integrations by platform and status
    List<JobPlatformIntegration> findByPlatformNameAndStatus(
            JobPlatformIntegration.PlatformName platformName,
            JobPlatformIntegration.IntegrationStatus status);

    // Get platform performance metrics
    @Query("SELECT jpi.platformName, " +
            "AVG(jpi.applicationsCount) as avgApplications, " +
            "AVG(jpi.viewsCount) as avgViews, " +
            "COUNT(jpi) as totalJobs " +
            "FROM JobPlatformIntegration jpi " +
            "WHERE jpi.applicationsCount IS NOT NULL " +
            "GROUP BY jpi.platformName")
    List<Object[]> getPlatformPerformanceMetrics();

    // Find integrations that failed recently
    @Query("SELECT jpi FROM JobPlatformIntegration jpi WHERE " +
            "jpi.status = 'FAILED' AND jpi.updatedAt > :sinceTime")
    List<JobPlatformIntegration> findFailedIntegrationsSince(@Param("sinceTime") LocalDateTime sinceTime);

    // Check if job is posted on specific platform
    @Query("SELECT CASE WHEN COUNT(jpi) > 0 THEN true ELSE false END " +
            "FROM JobPlatformIntegration jpi WHERE " +
            "jpi.job.id = :jobId AND jpi.platformName = :platformName")
    Boolean isJobPostedOnPlatform(@Param("jobId") Long jobId,
                                  @Param("platformName") JobPlatformIntegration.PlatformName platformName);

    // Find integrations with high application counts (successful postings)
    @Query("SELECT jpi FROM JobPlatformIntegration jpi WHERE " +
            "jpi.applicationsCount >= :minApplications " +
            "ORDER BY jpi.applicationsCount DESC")
    List<JobPlatformIntegration> findSuccessfulPostings(@Param("minApplications") Integer minApplications);

    // NEW: Country-specific platform integration queries
    @Query("SELECT jpi FROM JobPlatformIntegration jpi WHERE jpi.job.country = :country")
    List<JobPlatformIntegration> findByCountry(@Param("country") String country);

    @Query("SELECT jpi FROM JobPlatformIntegration jpi WHERE " +
            "jpi.job.country = :country AND jpi.platformName = :platformName")
    List<JobPlatformIntegration> findByCountryAndPlatform(@Param("country") String country,
                                                          @Param("platformName") JobPlatformIntegration.PlatformName platformName);

    @Query("SELECT jpi.platformName, COUNT(jpi) FROM JobPlatformIntegration jpi " +
            "WHERE jpi.job.country = :country GROUP BY jpi.platformName")
    List<Object[]> countIntegrationsByPlatformForCountry(@Param("country") String country);

    @Query("SELECT jpi.job.country, jpi.platformName, COUNT(jpi) " +
            "FROM JobPlatformIntegration jpi GROUP BY jpi.job.country, jpi.platformName")
    List<Object[]> countIntegrationsByCountryAndPlatform();

    // Find most successful platforms by country
    @Query("SELECT jpi.job.country, jpi.platformName, AVG(jpi.applicationsCount) " +
            "FROM JobPlatformIntegration jpi " +
            "WHERE jpi.applicationsCount IS NOT NULL " +
            "GROUP BY jpi.job.country, jpi.platformName " +
            "ORDER BY jpi.job.country, AVG(jpi.applicationsCount) DESC")
    List<Object[]> getPlatformPerformanceByCountry();

    // Check platform usage by country
    @Query("SELECT CASE WHEN COUNT(jpi) > 0 THEN true ELSE false END " +
            "FROM JobPlatformIntegration jpi WHERE " +
            "jpi.job.country = :country AND jpi.platformName = :platformName")
    Boolean isPlatformUsedInCountry(@Param("country") String country,
                                    @Param("platformName") JobPlatformIntegration.PlatformName platformName);
}
