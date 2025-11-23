package com.hirebotx.repositories;

import com.hirebotx.entities.TalentPoolCandidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TalentPoolCandidateRepository extends JpaRepository<TalentPoolCandidate, Long> {

    // Find all candidates in a talent pool
    List<TalentPoolCandidate> findByTalentPoolId(Long talentPoolId);

    // Find all candidates in a talent pool with pagination
    Page<TalentPoolCandidate> findByTalentPoolId(Long talentPoolId, Pageable pageable);

    // Find specific candidate in a talent pool
    Optional<TalentPoolCandidate> findByTalentPoolIdAndCandidateId(Long talentPoolId, Long candidateId);

    // Find all talent pools a candidate belongs to
    List<TalentPoolCandidate> findByCandidateId(Long candidateId);

    // Find highly matched candidates (score >= 85)
    @Query("SELECT tpc FROM TalentPoolCandidate tpc WHERE tpc.matchScore >= :minScore")
    List<TalentPoolCandidate> findHighlyMatchedCandidates(@Param("minScore") Double minScore);

    // Find available candidates in talent pools
    List<TalentPoolCandidate> findByIsAvailableTrue();

    // Find candidates by source
    List<TalentPoolCandidate> findBySource(TalentPoolCandidate.CandidateSource source);

    // Count candidates in talent pool by availability
    @Query("SELECT COUNT(tpc) FROM TalentPoolCandidate tpc WHERE " +
            "tpc.talentPool.id = :talentPoolId AND tpc.isAvailable = :available")
    Long countCandidatesByAvailability(@Param("talentPoolId") Long talentPoolId,
                                       @Param("available") Boolean available);

    // Get candidate match statistics for a talent pool
    @Query("SELECT " +
            "AVG(tpc.matchScore) as avgMatchScore, " +
            "MAX(tpc.matchScore) as maxMatchScore, " +
            "MIN(tpc.matchScore) as minMatchScore, " +
            "COUNT(tpc) as totalCandidates " +
            "FROM TalentPoolCandidate tpc WHERE tpc.talentPool.id = :talentPoolId")
    Object[] getTalentPoolMatchStatistics(@Param("talentPoolId") Long talentPoolId);

    // Find candidates that need to be contacted (not contacted recently)
    @Query("SELECT tpc FROM TalentPoolCandidate tpc WHERE " +
            "tpc.isAvailable = true AND " +
            "(tpc.lastContactedAt IS NULL OR tpc.lastContactedAt < :cutoffDate)")
    List<TalentPoolCandidate> findCandidatesNeedingContact(@Param("cutoffDate") java.time.LocalDateTime cutoffDate);

    // Check if candidate already exists in talent pool
    @Query("SELECT CASE WHEN COUNT(tpc) > 0 THEN true ELSE false END " +
            "FROM TalentPoolCandidate tpc WHERE " +
            "tpc.talentPool.id = :talentPoolId AND tpc.candidate.id = :candidateId")
    Boolean existsInTalentPool(@Param("talentPoolId") Long talentPoolId,
                               @Param("candidateId") Long candidateId);

    // Find top matched candidates in a talent pool
    @Query("SELECT tpc FROM TalentPoolCandidate tpc WHERE " +
            "tpc.talentPool.id = :talentPoolId " +
            "ORDER BY tpc.matchScore DESC")
    Page<TalentPoolCandidate> findTopCandidatesInPool(@Param("talentPoolId") Long talentPoolId,
                                                      Pageable pageable);
}
