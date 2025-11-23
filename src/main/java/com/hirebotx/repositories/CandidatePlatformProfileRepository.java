package com.hirebotx.repositories;

import com.hirebotx.entities.CandidatePlatformProfile;
import com.hirebotx.entities.JobPlatformIntegration.PlatformName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CandidatePlatformProfileRepository extends JpaRepository<CandidatePlatformProfile, Long> {

    // Find profile by candidate and platform
    Optional<CandidatePlatformProfile> findByCandidateIdAndPlatformName(Long candidateId, PlatformName platformName);

    // Find all platform profiles for a candidate
    List<CandidatePlatformProfile> findByCandidateId(Long candidateId);

    // Find profiles by platform
    List<CandidatePlatformProfile> findByPlatformName(PlatformName platformName);

    // Find LinkedIn profiles specifically
   // List<CandidatePlatformProfile> findByPlatformName(PlatformName.LINKEDIN);
    // Keep this for convenience if you want
    @Query("SELECT cpp FROM CandidatePlatformProfile cpp WHERE cpp.platformName = 'LINKEDIN'")
    List<CandidatePlatformProfile> findLinkedInProfiles();

    // Find profiles with valid API tokens (for automated messaging)
    @Query("SELECT cpp FROM CandidatePlatformProfile cpp WHERE " +
            "cpp.platformName = :platformName " +
            "AND cpp.apiAccessToken IS NOT NULL " +
            "AND (cpp.apiTokenExpiresAt IS NULL OR cpp.apiTokenExpiresAt > :currentTime) " +
            "AND cpp.isActive = true")
    List<CandidatePlatformProfile> findProfilesWithValidTokens(
            @Param("platformName") PlatformName platformName,
            @Param("currentTime") LocalDateTime currentTime);

    // Find recently updated profiles (for fresh data)
    @Query("SELECT cpp FROM CandidatePlatformProfile cpp WHERE " +
            "cpp.lastUpdatedOnPlatform >= :sinceDate " +
            "ORDER BY cpp.lastUpdatedOnPlatform DESC")
    List<CandidatePlatformProfile> findRecentlyUpdatedProfiles(@Param("sinceDate") LocalDateTime sinceDate);

    // Find profiles by source (AI_SCRAPED, MANUAL_ADD, etc.)
    List<CandidatePlatformProfile> findBySource(CandidatePlatformProfile.ProfileSource source);

    // Find profiles by current company (for targeted sourcing)
    List<CandidatePlatformProfile> findByCurrentCompany(String currentCompany);

    // Find profiles by location
    List<CandidatePlatformProfile> findByLocation(String location);

    // Find profiles that need token refresh
    @Query("SELECT cpp FROM CandidatePlatformProfile cpp WHERE " +
            "cpp.apiTokenExpiresAt IS NOT NULL " +
            "AND cpp.apiTokenExpiresAt BETWEEN :startDate AND :endDate " +
            "AND cpp.isActive = true")
    List<CandidatePlatformProfile> findProfilesNeedingTokenRefresh(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // Count profiles by platform
    @Query("SELECT cpp.platformName, COUNT(cpp) FROM CandidatePlatformProfile cpp GROUP BY cpp.platformName")
    List<Object[]> countProfilesByPlatform();

    // Find profiles by platform profile ID (LinkedIn profile ID, etc.)
    Optional<CandidatePlatformProfile> findByPlatformProfileId(String platformProfileId);

    // Find active LinkedIn profiles for messaging
    @Query("SELECT cpp FROM CandidatePlatformProfile cpp WHERE " +
            "cpp.platformName = 'LINKEDIN' " +
            "AND cpp.isActive = true " +
            "AND cpp.apiAccessToken IS NOT NULL")
    List<CandidatePlatformProfile> findActiveLinkedInProfiles();

    // Find profiles with specific headline keywords
    @Query("SELECT cpp FROM CandidatePlatformProfile cpp WHERE " +
            "cpp.profileHeadline LIKE %:keyword%")
    List<CandidatePlatformProfile> findByHeadlineKeyword(@Param("keyword") String keyword);

    // Find profiles from top companies (for premium candidate sourcing)
    @Query("SELECT cpp FROM CandidatePlatformProfile cpp WHERE " +
            "cpp.currentCompany IN :companies " +
            "AND cpp.isActive = true")
    List<CandidatePlatformProfile> findProfilesFromCompanies(@Param("companies") List<String> companies);

    // Check if candidate has LinkedIn profile
    @Query("SELECT CASE WHEN COUNT(cpp) > 0 THEN true ELSE false END " +
            "FROM CandidatePlatformProfile cpp WHERE " +
            "cpp.candidate.id = :candidateId AND cpp.platformName = 'LINKEDIN'")
    Boolean hasLinkedInProfile(@Param("candidateId") Long candidateId);

    // Find profiles with connection count above threshold (influencers)
    @Query("SELECT cpp FROM CandidatePlatformProfile cpp WHERE " +
            "cpp.connectionsCount >= :minConnections " +
            "ORDER BY cpp.connectionsCount DESC")
    List<CandidatePlatformProfile> findProfilesWithHighConnections(@Param("minConnections") Integer minConnections);
}