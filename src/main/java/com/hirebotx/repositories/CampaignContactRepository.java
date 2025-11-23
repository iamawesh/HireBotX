package com.hirebotx.repositories;

import com.hirebotx.entities.CampaignContact;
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
public interface CampaignContactRepository extends JpaRepository<CampaignContact, Long> {

    // Find contacts by campaign
    List<CampaignContact> findByCampaignId(Long campaignId);

    // Find contacts by campaign with pagination
    Page<CampaignContact> findByCampaignId(Long campaignId, Pageable pageable);

    // Find contacts by candidate
    List<CampaignContact> findByCandidateId(Long candidateId);

    // Find contacts by status
    List<CampaignContact> findByStatus(CampaignContact.ContactStatus status);

    // Find contacts by campaign and status
    List<CampaignContact> findByCampaignIdAndStatus(Long campaignId, CampaignContact.ContactStatus status);

    // Find specific campaign-candidate contact
    Optional<CampaignContact> findByCampaignIdAndCandidateId(Long campaignId, Long candidateId);

    // Find contacts that need follow-up
    @Query("SELECT cc FROM CampaignContact cc WHERE " +
            "cc.status = 'CONTACTED' " +
            "AND cc.responseReceived = false " +
            "AND cc.nextFollowUpAt <= :currentTime")
    List<CampaignContact> findContactsNeedingFollowUp(@Param("currentTime") LocalDateTime currentTime);

    // Find pending contacts (not yet contacted)
    @Query("SELECT cc FROM CampaignContact cc WHERE " +
            "cc.status = 'PENDING' " +
            "AND cc.campaign.status = 'ACTIVE' " +
            "AND cc.campaign.autoSendEnabled = true")
    List<CampaignContact> findPendingContacts();

    // Count contacts by status for campaign
    @Query("SELECT cc.status, COUNT(cc) FROM CampaignContact cc WHERE cc.campaign.id = :campaignId GROUP BY cc.status")
    List<Object[]> countContactsByStatusForCampaign(@Param("campaignId") Long campaignId);

    // Get campaign response statistics
    @Query("SELECT " +
            "COUNT(cc) as totalContacts, " +
            "SUM(CASE WHEN cc.responseReceived = true THEN 1 ELSE 0 END) as responded, " +
            "SUM(CASE WHEN cc.status = 'RESPONDED' THEN 1 ELSE 0 END) as positiveResponses " +
            "FROM CampaignContact cc WHERE cc.campaign.id = :campaignId")
    Object[] getCampaignResponseStats(@Param("campaignId") Long campaignId);

    // Find contacts with high engagement (multiple responses)
    @Query("SELECT cc FROM CampaignContact cc WHERE " +
            "cc.contactAttempts >= :minAttempts " +
            "AND cc.responseReceived = true")
    List<CampaignContact> findHighEngagementContacts(@Param("minAttempts") Integer minAttempts);

    // Find contacts created in date range
    @Query("SELECT cc FROM CampaignContact cc WHERE cc.createdAt BETWEEN :startDate AND :endDate")
    List<CampaignContact> findContactsByDateRange(@Param("startDate") LocalDateTime startDate,
                                                  @Param("endDate") LocalDateTime endDate);

    // Find contacts by campaign and candidate status
    @Query("SELECT cc FROM CampaignContact cc WHERE " +
            "cc.campaign.id = :campaignId " +
            "AND cc.candidate.status = :candidateStatus")
    List<CampaignContact> findByCampaignIdAndCandidateStatus(@Param("campaignId") Long campaignId,
                                                             @Param("candidateStatus") String candidateStatus);

    // Count daily contacts for campaign (for rate limiting)
    @Query("SELECT COUNT(cc) FROM CampaignContact cc WHERE " +
            "cc.campaign.id = :campaignId " +
            "AND cc.lastContactAt >= :startOfDay")
    Long countDailyContactsForCampaign(@Param("campaignId") Long campaignId,
                                       @Param("startOfDay") LocalDateTime startOfDay);

    // Find failed contacts for retry
    @Query("SELECT cc FROM CampaignContact cc WHERE " +
            "cc.status = 'FAILED' " +
            "AND cc.contactAttempts < 3 " + // Max 3 attempts
            "AND (cc.lastContactAt IS NULL OR cc.lastContactAt <= :retryTime)")
    List<CampaignContact> findFailedContactsForRetry(@Param("retryTime") LocalDateTime retryTime);

    // Find bounced contacts (email bounce)
   // List<CampaignContact> findByStatus(CampaignContact.ContactStatus.BOUNCED);

    // Find contacts that unsubscribed
   // List<CampaignContact> findByStatus(CampaignContact.ContactStatus.UNSUBSCRIBED);
    @Query("SELECT cc FROM CampaignContact cc WHERE cc.status = 'BOUNCED'")
    List<CampaignContact> findBouncedContacts();

    @Query("SELECT cc FROM CampaignContact cc WHERE cc.status = 'UNSUBSCRIBED'")
    List<CampaignContact> findUnsubscribedContacts();
}