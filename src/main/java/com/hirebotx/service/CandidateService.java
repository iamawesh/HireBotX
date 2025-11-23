package com.hirebotx.service;

import com.hirebotx.entities.Candidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CandidateService {
    // Core candidate operations
    Candidate getCandidateById(Long candidateId);
    Candidate getCandidateByEmail(String email);
    Page<Candidate> searchCandidates(String skills, String experienceLevel, String location,
                                     Integer minExperience, Integer maxExperience, Pageable pageable);
    List<Candidate> fullTextSearch(String keyword);
    List<Candidate> getAvailableCandidates();
    List<Candidate> getCandidatesByStatus(Candidate.CandidateStatus status);
    Long getTotalCandidatesCount();
    List<Object[]> getCandidateStatusStats();
    List<Candidate> findCandidatesBySkill(String skill);
    List<Candidate> getRecentCandidates(Pageable pageable);

    // HR actions on AI-found candidates
    void shortlistCandidate(Long candidateId, Long jobId);
    void rejectCandidate(Long candidateId, Long jobId);
    void scheduleInterview(Long candidateId, Long jobId);
    void markCandidateResponded(Long candidateId, boolean interested, String notes);

    // NEW: Country-specific methods
    List<Candidate> getCandidatesByCountry(String country);
    Page<Candidate> getCandidatesByCountryAndStatus(String country, Candidate.CandidateStatus status, Pageable pageable);
    List<Candidate> getCandidatesByCountryAndSkills(String country, String skills);
    List<Object[]> getCandidateCountByCountry();
    List<Object[]> getCandidateCountByLocation();
    void detectAndUpdateCandidateCountries();

    // Talent Pool methods
    List<Candidate> getCandidatesForTalentPool(Long talentPoolId);
    void addCandidateToTalentPool(Long candidateId, Long talentPoolId, Double matchScore, String matchReason);
    void removeCandidateFromTalentPool(Long candidateId, Long talentPoolId);
}