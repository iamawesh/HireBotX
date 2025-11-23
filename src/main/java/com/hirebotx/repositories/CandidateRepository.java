package com.hirebotx.repositories;

import com.hirebotx.entities.Candidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    // Find candidate by email
    Optional<Candidate> findByEmail(String email);

    // Check if email exists
    Boolean existsByEmail(String email);

    // Find candidates by experience level
    List<Candidate> findByExperienceLevel(Candidate.ExperienceLevel experienceLevel);

    // Find candidates by location
    Page<Candidate> findByLocation(String location, Pageable pageable);

    // Find candidates by status
    List<Candidate> findByStatus(Candidate.CandidateStatus status);

    // Search candidates with multiple criteria
    @Query("SELECT c FROM Candidate c WHERE " +
            "(:skills IS NULL OR c.skills LIKE %:skills%) " +
            "AND (:experienceLevel IS NULL OR c.experienceLevel = :experienceLevel) " +
            "AND (:location IS NULL OR c.location LIKE %:location%) " +
            "AND (:minExperience IS NULL OR c.yearsOfExperience >= :minExperience) " +
            "AND (:maxExperience IS NULL OR c.yearsOfExperience <= :maxExperience)")
    Page<Candidate> searchCandidates(@Param("skills") String skills,
                                     @Param("experienceLevel") Candidate.ExperienceLevel experienceLevel,
                                     @Param("location") String location,
                                     @Param("minExperience") Integer minExperience,
                                     @Param("maxExperience") Integer maxExperience,
                                     Pageable pageable);

    // Full-text search in skills and resume text
    @Query(value = "SELECT * FROM candidates c WHERE " +
            "MATCH(c.skills, c.resume_text) AGAINST (:keyword IN NATURAL LANGUAGE MODE)",
            nativeQuery = true)
    List<Candidate> fullTextSearch(@Param("keyword") String keyword);

    // Find available candidates (for new opportunities)
    @Query("SELECT c FROM Candidate c WHERE c.status IN ('AVAILABLE', 'CONTACTED')")
    List<Candidate> findAvailableCandidates();

    // Find candidates by skills list (exact match)
    @Query("SELECT c FROM Candidate c WHERE c.skills LIKE %:skill%")
    List<Candidate> findBySkill(@Param("skill") String skill);

    // Count candidates by status
    @Query("SELECT c.status, COUNT(c) FROM Candidate c GROUP BY c.status")
    List<Object[]> countCandidatesByStatus();

    // Find candidates with resume
    @Query("SELECT c FROM Candidate c WHERE c.resumeFilePath IS NOT NULL")
    Page<Candidate> findCandidatesWithResume(Pageable pageable);

    // Find candidates by source (AI_SEARCH, MANUAL_UPLOAD, etc.)
    List<Candidate> findBySource(Candidate.CandidateSource source);

    // Find candidates by current company
    Page<Candidate> findByCurrentCompany(String company, Pageable pageable);

    // Find candidates with salary expectations in range
    @Query("SELECT c FROM Candidate c WHERE " +
            "c.expectedSalary BETWEEN :minSalary AND :maxSalary " +
            "AND c.status IN ('AVAILABLE', 'CONTACTED')")
    List<Candidate> findCandidatesBySalaryRange(@Param("minSalary") Double minSalary,
                                                @Param("maxSalary") Double maxSalary);

    // Count total candidates for dashboard
    @Query("SELECT COUNT(c) FROM Candidate c")
    Long getTotalCandidatesCount();

    // Get recently added candidates
    @Query("SELECT c FROM Candidate c ORDER BY c.createdAt DESC")
    Page<Candidate> findRecentCandidates(Pageable pageable);

    // NEW: Country-specific candidate queries
    @Query("SELECT c FROM Candidate c WHERE c.location LIKE %:country%")
    List<Candidate> findByCountry(@Param("country") String country);

    @Query("SELECT c.location, COUNT(c) FROM Candidate c GROUP BY c.location")
    List<Object[]> countCandidatesByLocation();

    @Query("SELECT c FROM Candidate c WHERE " +
            "(:country IS NULL OR c.location LIKE %:country%) " +
            "AND (:status IS NULL OR c.status = :status)")
    Page<Candidate> findCandidatesByCountryAndStatus(@Param("country") String country,
                                                     @Param("status") Candidate.CandidateStatus status,
                                                     Pageable pageable);

    // Find candidates for specific country with skills
    @Query("SELECT c FROM Candidate c WHERE " +
            "c.location LIKE %:country% AND c.skills LIKE %:skills%")
    List<Candidate> findByCountryAndSkills(@Param("country") String country,
                                           @Param("skills") String skills);
}
