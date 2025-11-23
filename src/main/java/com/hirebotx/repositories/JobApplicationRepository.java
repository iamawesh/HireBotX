package com.hirebotx.repositories;

import com.hirebotx.entities.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    // Find application by job and candidate
    Optional<JobApplication> findByJobIdAndCandidateId(Long jobId, Long candidateId);

    // Find all applications for a job
    List<JobApplication> findByJobId(Long jobId);

    // Find all applications for a candidate
    List<JobApplication> findByCandidateId(Long candidateId);

    // Find applications by status
    List<JobApplication> findByStatus(JobApplication.ApplicationStatus status);

    // Find applications by job and status
    List<JobApplication> findByJobIdAndStatus(Long jobId, JobApplication.ApplicationStatus status);

    // Find applications with pagination
    Page<JobApplication> findByJobId(Long jobId, Pageable pageable);

    // Search applications with multiple criteria
    @Query("SELECT ja FROM JobApplication ja WHERE " +
            "ja.job.id = :jobId " +
            "AND (:status IS NULL OR ja.status = :status) " +
            "AND (:minMatchScore IS NULL OR ja.matchScore >= :minMatchScore) " +
            "AND (:contactMethod IS NULL OR ja.contactMethod = :contactMethod)")
    Page<JobApplication> findApplicationsByJobWithFilters(
            @Param("jobId") Long jobId,
            @Param("status") JobApplication.ApplicationStatus status,
            @Param("minMatchScore") Double minMatchScore,
            @Param("contactMethod") JobApplication.ContactMethod contactMethod,
            Pageable pageable);

    // Find high-match applications (for priority handling)
    @Query("SELECT ja FROM JobApplication ja WHERE ja.matchScore >= :minScore AND ja.status = 'AI_MATCHED'")
    List<JobApplication> findHighMatchApplications(@Param("minScore") Double minScore);

    // Count applications by status for a job
    @Query("SELECT ja.status, COUNT(ja) FROM JobApplication ja WHERE ja.job.id = :jobId GROUP BY ja.status")
    List<Object[]> countApplicationsByStatusForJob(@Param("jobId") Long jobId);

    // Find applications that need follow-up
    @Query("SELECT ja FROM JobApplication ja WHERE " +
            "ja.status IN ('CONTACTED', 'EMAIL_SENT', 'WHATSAPP_SENT', 'LINKEDIN_MESSAGE_SENT') " +
            "AND ja.responseReceived = false " +
            "AND ja.nextFollowUpAt <= :currentDate")
    List<JobApplication> findApplicationsNeedingFollowUp(@Param("currentDate") LocalDateTime currentDate);

    // Find applications contacted but not responded
    @Query("SELECT ja FROM JobApplication ja WHERE " +
            "ja.contactedAt IS NOT NULL " +
            "AND ja.responseReceived = false " +
            "AND ja.status NOT IN ('NOT_INTERESTED', 'REJECTED', 'HIRED', 'WITHDRAWN')")
    List<JobApplication> findPendingResponseApplications();

    // Get average match score for a job
    @Query("SELECT AVG(ja.matchScore) FROM JobApplication ja WHERE ja.job.id = :jobId")
    Double getAverageMatchScoreForJob(@Param("jobId") Long jobId);

    // Find applications by contact method
    List<JobApplication> findByContactMethod(JobApplication.ContactMethod contactMethod);

    // Find applications with successful contact (any method)
    @Query("SELECT ja FROM JobApplication ja WHERE " +
            "(ja.emailSent = true OR ja.whatsappSent = true OR ja.linkedinMessageSent = true OR ja.linkedinInmailSent = true)")
    Page<JobApplication> findContactedApplications(Pageable pageable);

    // Count total applications for dashboard
    @Query("SELECT COUNT(ja) FROM JobApplication ja WHERE ja.job.createdBy.id = :userId")
    Long countApplicationsByUser(@Param("userId") Long userId);

    // Get application response rate statistics
    @Query("SELECT " +
            "COUNT(ja) as total, " +
            "SUM(CASE WHEN ja.responseReceived = true THEN 1 ELSE 0 END) as responded, " +
            "SUM(CASE WHEN ja.status = 'INTERESTED' THEN 1 ELSE 0 END) as interested " +
            "FROM JobApplication ja WHERE ja.job.id = :jobId")
    Object[] getApplicationStatsForJob(@Param("jobId") Long jobId);

    // Find duplicate applications (same candidate applied to multiple jobs from same company)
    @Query("SELECT ja FROM JobApplication ja WHERE " +
            "ja.candidate.id = :candidateId " +
            "AND ja.job.createdBy.companyName = :companyName " +
            "AND ja.id != :excludeApplicationId")
    List<JobApplication> findDuplicateApplications(
            @Param("candidateId") Long candidateId,
            @Param("companyName") String companyName,
            @Param("excludeApplicationId") Long excludeApplicationId);

    // Find applications created in date range
    @Query("SELECT ja FROM JobApplication ja WHERE ja.createdAt BETWEEN :startDate AND :endDate")
    List<JobApplication> findApplicationsByDateRange(@Param("startDate") LocalDateTime startDate,
                                                     @Param("endDate") LocalDateTime endDate);

    // Add to JobApplicationRepository
    @Query("SELECT ja FROM JobApplication ja WHERE " +
            "ja.candidate.id = :candidateId AND ja.status IN :statuses")
    List<JobApplication> findByCandidateIdAndStatusIn(@Param("candidateId") Long candidateId,
                                                      @Param("statuses") List<JobApplication.ApplicationStatus> statuses);


    // Add to JobApplicationRepository
    @Query("SELECT ja FROM JobApplication ja WHERE ja.job.createdBy.id = :userId")
    List<JobApplication> findByJobCreatedById(@Param("userId") Long userId);

    @Query("SELECT COUNT(ja) FROM JobApplication ja WHERE ja.job.createdBy.id = :userId")
    Long countByUserId(@Param("userId") Long userId);

    @Query("SELECT ja FROM JobApplication ja WHERE ja.job.createdBy.id = :userId AND ja.status = :status")
    List<JobApplication> findByJobCreatedByIdAndStatus(@Param("userId") Long userId,
                                                       @Param("status") JobApplication.ApplicationStatus status);
}
