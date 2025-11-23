package com.hirebotx.repositories;

import com.hirebotx.entities.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    // Find jobs by user ID with pagination
    Page<Job> findByCreatedById(Long userId, Pageable pageable);

    // Find jobs by status
    List<Job> findByStatus(Job.JobStatus status);

    // Find active jobs (ACTIVE status and not expired)
    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' AND (j.expiresAt IS NULL OR j.expiresAt > :currentDate)")
    List<Job> findActiveJobs(@Param("currentDate") LocalDateTime currentDate);

    // Search jobs with multiple criteria
    @Query("SELECT j FROM Job j WHERE " +
            "(:search IS NULL OR j.title LIKE %:search% OR j.description LIKE %:search%) " +
            "AND (:location IS NULL OR j.location LIKE %:location%) " +
            "AND (:employmentType IS NULL OR j.employmentType = :employmentType) " +
            "AND j.status = 'ACTIVE'")
    Page<Job> searchJobs(@Param("search") String search,
                         @Param("location") String location,
                         @Param("employmentType") Job.EmploymentType employmentType,
                         Pageable pageable);

    // Count active jobs by user
    @Query("SELECT COUNT(j) FROM Job j WHERE j.createdBy.id = :userId AND j.status = 'ACTIVE'")
    Long countActiveJobsByUser(@Param("userId") Long userId);

    // Find jobs expiring soon (within next 7 days)
    @Query("SELECT j FROM Job j WHERE j.expiresAt BETWEEN :startDate AND :endDate AND j.status = 'ACTIVE'")
    List<Job> findJobsExpiringBetween(@Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);

    // Find jobs by experience level and location
    List<Job> findByExperienceLevelAndLocationAndStatus(Job.ExperienceLevel experienceLevel,
                                                        String location,
                                                        Job.JobStatus status);

    // Count jobs by status for dashboard
    @Query("SELECT j.status, COUNT(j) FROM Job j WHERE j.createdBy.id = :userId GROUP BY j.status")
    List<Object[]> countJobsByStatusForUser(@Param("userId") Long userId);

    // NEW: Platform-related queries
    @Query("SELECT j FROM Job j WHERE j.selectedPlatforms LIKE %:platform%")
    List<Job> findJobsUsingPlatform(@Param("platform") String platform);

    List<Job> findByAutoPlatformSelectionTrue();

    @Query("SELECT j FROM Job j WHERE j.selectedPlatforms IS NULL OR j.selectedPlatforms = ''")
    List<Job> findJobsWithoutPlatformSelection();

    // NEW: Country-specific queries
    List<Job> findByCountry(String country);

    List<Job> findByCountryAndStatus(String country, Job.JobStatus status);

    @Query("SELECT j FROM Job j WHERE j.country = :country AND j.status = 'ACTIVE'")
    List<Job> findActiveJobsByCountry(@Param("country") String country);

    @Query("SELECT j.country, COUNT(j) FROM Job j GROUP BY j.country")
    List<Object[]> countJobsByCountry();

    @Query("SELECT j FROM Job j WHERE " +
            "(:country IS NULL OR j.country = :country) " +
            "AND (:status IS NULL OR j.status = :status) " +
            "AND j.createdBy.id = :userId")
    Page<Job> findJobsByCountryAndStatus(@Param("userId") Long userId,
                                         @Param("country") String country,
                                         @Param("status") Job.JobStatus status,
                                         Pageable pageable);

    // Find jobs that need country detection (country is null but location exists)
    @Query("SELECT j FROM Job j WHERE j.country IS NULL AND j.location IS NOT NULL")
    List<Job> findJobsNeedingCountryDetection();

}
