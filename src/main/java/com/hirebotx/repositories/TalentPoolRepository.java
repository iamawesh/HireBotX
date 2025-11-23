package com.hirebotx.repositories;

import com.hirebotx.entities.TalentPool;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TalentPoolRepository extends JpaRepository<TalentPool, Long> {

    // Find talent pools by status
    List<TalentPool> findByStatus(TalentPool.TalentPoolStatus status);

    // Find active talent pools
    List<TalentPool> findByIsActiveTrue();

    // Find talent pools by country
    List<TalentPool> findByCountry(String country);

    // Find talent pools by experience level
    List<TalentPool> findByExperienceLevel(TalentPool.ExperienceLevel experienceLevel);

    // Find talent pools by location
    List<TalentPool> findByLocation(String location);

    // Search talent pools by name or description
    @Query("SELECT tp FROM TalentPool tp WHERE " +
            "(:search IS NULL OR tp.name LIKE %:search% OR tp.description LIKE %:search%) " +
            "AND (:country IS NULL OR tp.country = :country) " +
            "AND tp.isActive = true")
    Page<TalentPool> searchTalentPools(@Param("search") String search,
                                       @Param("country") String country,
                                       Pageable pageable);

    // Find talent pools with auto-refresh enabled
    List<TalentPool> findByAutoRefreshTrueAndIsActiveTrue();

    // Check if talent pool name exists
    @Query("SELECT CASE WHEN COUNT(tp) > 0 THEN true ELSE false END " +
            "FROM TalentPool tp WHERE tp.name = :name")
    Boolean existsByName(@Param("name") String name);

    // Count talent pools by status
    @Query("SELECT tp.status, COUNT(tp) FROM TalentPool tp GROUP BY tp.status")
    List<Object[]> countTalentPoolsByStatus();

    // Find talent pools with high candidate count
    @Query("SELECT tp FROM TalentPool tp WHERE tp.candidateCount >= :minCandidates " +
            "ORDER BY tp.candidateCount DESC")
    List<TalentPool> findPopularTalentPools(@Param("minCandidates") Integer minCandidates);

    // Find talent pools by skill
    @Query("SELECT DISTINCT tp FROM TalentPool tp JOIN tp.skills s WHERE s LIKE %:skill%")
    List<TalentPool> findBySkill(@Param("skill") String skill);

    // Get talent pool statistics
    @Query("SELECT " +
            "COUNT(tp) as totalPools, " +
            "SUM(tp.candidateCount) as totalCandidates, " +
            "AVG(tp.candidateCount) as avgCandidatesPerPool " +
            "FROM TalentPool tp WHERE tp.isActive = true")
    Object[] getTalentPoolStatistics();
}