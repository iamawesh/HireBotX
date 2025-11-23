package com.hirebotx.repositories;

import com.hirebotx.entities.AutomatedCampaign;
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
public interface AutomatedCampaignRepository extends JpaRepository<AutomatedCampaign, Long> {

    // Find campaigns by job
    List<AutomatedCampaign> findByJobId(Long jobId);

    // Find campaigns by status
    List<AutomatedCampaign> findByStatus(AutomatedCampaign.CampaignStatus status);

    // Find active campaigns (for automated processing)
    @Query("SELECT ac FROM AutomatedCampaign ac WHERE " +
            "ac.status = 'ACTIVE' " +
            "AND ac.autoSendEnabled = true " +
            "AND (ac.startDate IS NULL OR ac.startDate <= :currentTime) " +
            "AND (ac.endDate IS NULL OR ac.endDate >= :currentTime)")
    List<AutomatedCampaign> findActiveCampaigns(@Param("currentTime") LocalDateTime currentTime);

    // Find campaigns that need to be started (scheduled start)
    @Query("SELECT ac FROM AutomatedCampaign ac WHERE " +
            "ac.status = 'DRAFT' " +
            "AND ac.startDate IS NOT NULL " +
            "AND ac.startDate <= :currentTime " +
            "AND ac.autoSendEnabled = true")
    List<AutomatedCampaign> findCampaignsToStart(@Param("currentTime") LocalDateTime currentTime);

    // Find campaigns that need to be stopped (scheduled end)
    @Query("SELECT ac FROM AutomatedCampaign ac WHERE " +
            "ac.status = 'ACTIVE' " +
            "AND ac.endDate IS NOT NULL " +
            "AND ac.endDate <= :currentTime")
    List<AutomatedCampaign> findCampaignsToStop(@Param("currentTime") LocalDateTime currentTime);

    // Find campaigns by user (through job relationship)
    @Query("SELECT ac FROM AutomatedCampaign ac WHERE ac.job.createdBy.id = :userId")
    Page<AutomatedCampaign> findByUserId(@Param("userId") Long userId, Pageable pageable);

    // Find campaigns with pagination and filters
    @Query("SELECT ac FROM AutomatedCampaign ac WHERE " +
            "ac.job.createdBy.id = :userId " +
            "AND (:status IS NULL OR ac.status = :status) " +
            "AND (:search IS NULL OR ac.name LIKE %:search%)")
    Page<AutomatedCampaign> findCampaignsWithFilters(@Param("userId") Long userId,
                                                     @Param("status") AutomatedCampaign.CampaignStatus status,
                                                     @Param("search") String search,
                                                     Pageable pageable);

    // Count campaigns by status for user
    @Query("SELECT ac.status, COUNT(ac) FROM AutomatedCampaign ac WHERE ac.job.createdBy.id = :userId GROUP BY ac.status")
    List<Object[]> countCampaignsByStatusForUser(@Param("userId") Long userId);

    // Find campaigns with high match scores (successful campaigns)
    @Query("SELECT ac FROM AutomatedCampaign ac WHERE ac.minMatchScore >= :minScore")
    List<AutomatedCampaign> findHighQualityCampaigns(@Param("minScore") Double minScore);

    // Find campaigns that exceeded daily contact limits
    @Query("SELECT ac FROM AutomatedCampaign ac WHERE " +
            "ac.status = 'ACTIVE' " +
            "AND (SELECT COUNT(cc) FROM CampaignContact cc WHERE cc.campaign.id = ac.id AND cc.lastContactAt >= :startOfDay) " +
            ">= ac.maxDailyContacts")
    List<AutomatedCampaign> findCampaignsExceedingDailyLimit(@Param("startOfDay") LocalDateTime startOfDay);

    // Check if campaign name exists for job
    @Query("SELECT CASE WHEN COUNT(ac) > 0 THEN true ELSE false END " +
            "FROM AutomatedCampaign ac WHERE ac.name = :name AND ac.job.id = :jobId")
    Boolean existsByNameAndJobId(@Param("name") String name, @Param("jobId") Long jobId);

    // Find campaigns with LinkedIn contact method
    @Query("SELECT ac FROM AutomatedCampaign ac WHERE ac.contactMethods LIKE '%LINKEDIN%'")
    List<AutomatedCampaign> findCampaignsWithLinkedInContact();
}
