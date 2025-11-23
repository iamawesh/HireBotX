package com.hirebotx.service.impl;

import com.hirebotx.entities.*;
import com.hirebotx.repositories.CandidateRepository;
import com.hirebotx.repositories.JobApplicationRepository;
import com.hirebotx.repositories.TalentPoolCandidateRepository;
import com.hirebotx.repositories.TalentPoolRepository;
import com.hirebotx.service.CandidateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CandidateServiceImpl implements CandidateService {

    private final CandidateRepository candidateRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final TalentPoolRepository talentPoolRepository;
    private final TalentPoolCandidateRepository talentPoolCandidateRepository;

    @Override
    public Candidate getCandidateById(Long candidateId) {
        return candidateRepository.findById(candidateId)
                .orElseThrow(() -> new RuntimeException("Candidate not found with id: " + candidateId));
    }

    @Override
    public Candidate getCandidateByEmail(String email) {
        return candidateRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Candidate not found with email: " + email));
    }

    @Override
    public Page<Candidate> searchCandidates(String skills, String experienceLevel, String location,
                                            Integer minExperience, Integer maxExperience, Pageable pageable) {
        Candidate.ExperienceLevel level = null;
        if (experienceLevel != null) {
            try {
                level = Candidate.ExperienceLevel.valueOf(experienceLevel);
            } catch (IllegalArgumentException e) {
                log.warn("Invalid experience level: {}", experienceLevel);
            }
        }

        return candidateRepository.searchCandidates(skills, level, location, minExperience, maxExperience, pageable);
    }

    @Override
    public List<Candidate> fullTextSearch(String keyword) {
        return candidateRepository.fullTextSearch(keyword);
    }

    @Override
    public List<Candidate> getAvailableCandidates() {
        return candidateRepository.findAvailableCandidates();
    }

    @Override
    public List<Candidate> getCandidatesByStatus(Candidate.CandidateStatus status) {
        return candidateRepository.findByStatus(status);
    }

    @Override
    public Long getTotalCandidatesCount() {
        return candidateRepository.getTotalCandidatesCount();
    }

    @Override
    public List<Object[]> getCandidateStatusStats() {
        return candidateRepository.countCandidatesByStatus();
    }

    @Override
    public List<Candidate> findCandidatesBySkill(String skill) {
        return candidateRepository.findBySkill(skill);
    }

    @Override
    public List<Candidate> getRecentCandidates(Pageable pageable) {
        return candidateRepository.findRecentCandidates(pageable).getContent();
    }

    @Override
    @Transactional
    public void shortlistCandidate(Long candidateId, Long jobId) {
        Candidate candidate = getCandidateById(candidateId);

        // Update job application status
        JobApplication application = jobApplicationRepository.findByJobIdAndCandidateId(jobId, candidateId)
                .orElseThrow(() -> new RuntimeException("Job application not found"));

        application.updateStatus(JobApplication.ApplicationStatus.SHORTLISTED);
        jobApplicationRepository.save(application);

        log.info("Candidate {} shortlisted for job {}", candidate.getEmail(), jobId);
    }

    @Override
    @Transactional
    public void rejectCandidate(Long candidateId, Long jobId) {
        Candidate candidate = getCandidateById(candidateId);

        JobApplication application = jobApplicationRepository.findByJobIdAndCandidateId(jobId, candidateId)
                .orElseThrow(() -> new RuntimeException("Job application not found"));

        application.updateStatus(JobApplication.ApplicationStatus.REJECTED);
        jobApplicationRepository.save(application);

        log.info("Candidate {} rejected for job {}", candidate.getEmail(), jobId);
    }

    @Override
    @Transactional
    public void scheduleInterview(Long candidateId, Long jobId) {
        Candidate candidate = getCandidateById(candidateId);

        JobApplication application = jobApplicationRepository.findByJobIdAndCandidateId(jobId, candidateId)
                .orElseThrow(() -> new RuntimeException("Job application not found"));

        application.updateStatus(JobApplication.ApplicationStatus.INTERVIEW_SCHEDULED);
        jobApplicationRepository.save(application);

        candidate.setStatus(Candidate.CandidateStatus.INTERVIEWING);
        candidateRepository.save(candidate);

        log.info("Interview scheduled for candidate {} for job {}", candidate.getEmail(), jobId);
    }

    @Override
    @Transactional
    public void markCandidateResponded(Long candidateId, boolean interested, String notes) {
        Candidate candidate = getCandidateById(candidateId);

        if (interested) {
            candidate.setStatus(Candidate.CandidateStatus.INTERESTED);
        } else {
            candidate.setStatus(Candidate.CandidateStatus.NOT_INTERESTED);
        }

        candidateRepository.save(candidate);

        // Also update any active job applications for this candidate
        List<JobApplication> activeApplications = jobApplicationRepository.findByCandidateIdAndStatusIn(
                candidateId,
                List.of(
                        JobApplication.ApplicationStatus.CONTACTED,
                        JobApplication.ApplicationStatus.EMAIL_SENT,
                        JobApplication.ApplicationStatus.WHATSAPP_SENT,
                        JobApplication.ApplicationStatus.LINKEDIN_MESSAGE_SENT
                )
        );

        for (JobApplication application : activeApplications) {
            if (interested) {
                application.updateStatus(JobApplication.ApplicationStatus.INTERESTED);
            } else {
                application.updateStatus(JobApplication.ApplicationStatus.NOT_INTERESTED);
            }
            application.setResponseNotes(notes);
            application.setRespondedAt(LocalDateTime.now());
            jobApplicationRepository.save(application);
        }

        log.info("Candidate {} marked as {} with notes: {}", candidate.getEmail(),
                interested ? "INTERESTED" : "NOT_INTERESTED", notes);
        log.info("Candidate {} marked as {} with notes: {}", candidate.getEmail(),
                interested ? "INTERESTED" : "NOT INTERESTED", notes);
    }

    // NEW: Country-specific methods

    @Override
    public List<Candidate> getCandidatesByCountry(String country) {
        return candidateRepository.findByCountry(country);
    }

    @Override
    public Page<Candidate> getCandidatesByCountryAndStatus(String country, Candidate.CandidateStatus status, Pageable pageable) {
        return candidateRepository.findCandidatesByCountryAndStatus(country, status, pageable);
    }

    @Override
    public List<Candidate> getCandidatesByCountryAndSkills(String country, String skills) {
        return candidateRepository.findByCountryAndSkills(country, skills);
    }

    @Override
    public List<Object[]> getCandidateCountByCountry() {
        return candidateRepository.countCandidatesByLocation(); // Uses location for country grouping
    }

    @Override
    public List<Object[]> getCandidateCountByLocation() {
        return candidateRepository.countCandidatesByLocation();
    }

    @Override
    @Transactional
    public void detectAndUpdateCandidateCountries() {
        List<Candidate> candidates = candidateRepository.findAll();
        int updatedCount = 0;

        for (Candidate candidate : candidates) {
            if (candidate.getCountry() == null && candidate.getLocation() != null) {
                String detectedCountry = detectCountryFromLocation(candidate.getLocation());
                candidate.setCountry(detectedCountry);
                candidateRepository.save(candidate);
                updatedCount++;
                log.debug("Updated country for candidate {}: {} -> {}",
                        candidate.getEmail(), candidate.getLocation(), detectedCountry);
            }
        }

        log.info("Updated country for {} candidates", updatedCount);
    }

    // Talent Pool methods

    @Override
    public List<Candidate> getCandidatesForTalentPool(Long talentPoolId) {
        TalentPool talentPool = talentPoolRepository.findById(talentPoolId)
                .orElseThrow(() -> new RuntimeException("Talent pool not found with id: " + talentPoolId));

        return talentPoolCandidateRepository.findByTalentPoolId(talentPoolId)
                .stream()
                .map(TalentPoolCandidate::getCandidate)
                .toList();
    }

    @Override
    @Transactional
    public void addCandidateToTalentPool(Long candidateId, Long talentPoolId, Double matchScore, String matchReason) {
        Candidate candidate = getCandidateById(candidateId);
        TalentPool talentPool = talentPoolRepository.findById(talentPoolId)
                .orElseThrow(() -> new RuntimeException("Talent pool not found with id: " + talentPoolId));

        // Check if candidate already in pool
        if (talentPoolCandidateRepository.existsInTalentPool(talentPoolId, candidateId)) {
            throw new RuntimeException("Candidate already exists in talent pool");
        }

        TalentPoolCandidate poolCandidate = TalentPoolCandidate.builder()
                .talentPool(talentPool)
                .candidate(candidate)
                .matchScore(matchScore)
                .matchReason(matchReason)
                .source(TalentPoolCandidate.CandidateSource.AI_DISCOVERED)
                .isAvailable(true)
                .build();

        talentPoolCandidateRepository.save(poolCandidate);

        // Update talent pool candidate count
        talentPool.setCandidateCount(talentPool.getCandidateCount() + 1);
        talentPoolRepository.save(talentPool);

        log.info("Candidate {} added to talent pool {} with match score {}",
                candidate.getEmail(), talentPool.getName(), matchScore);
    }

    @Override
    @Transactional
    public void removeCandidateFromTalentPool(Long candidateId, Long talentPoolId) {
        TalentPoolCandidate poolCandidate = talentPoolCandidateRepository
                .findByTalentPoolIdAndCandidateId(talentPoolId, candidateId)
                .orElseThrow(() -> new RuntimeException("Candidate not found in talent pool"));

        talentPoolCandidateRepository.delete(poolCandidate);

        // Update talent pool candidate count
        TalentPool talentPool = talentPoolRepository.findById(talentPoolId).orElse(null);
        if (talentPool != null && talentPool.getCandidateCount() > 0) {
            talentPool.setCandidateCount(talentPool.getCandidateCount() - 1);
            talentPoolRepository.save(talentPool);
        }

        log.info("Candidate {} removed from talent pool {}", candidateId, talentPoolId);
    }

    // Country detection helper (same as JobService)
    private String detectCountryFromLocation(String location) {
        if (location == null) return "Global";

        String locationLower = location.toLowerCase();

        if (locationLower.contains("india") || locationLower.contains("delhi") ||
                locationLower.contains("mumbai") || locationLower.contains("bangalore") ||
                locationLower.contains("chennai") || locationLower.contains("hyderabad")) {
            return "India";
        } else if (locationLower.contains("malaysia") || locationLower.contains("kuala") ||
                locationLower.contains("penang") || locationLower.contains("johor")) {
            return "Malaysia";
        } else if (locationLower.contains("dubai") || locationLower.contains("uae") ||
                locationLower.contains("abu dhabi") || locationLower.contains("saudi") ||
                locationLower.contains("riyadh") || locationLower.contains("qatar")) {
            return "Middle East";
        } else if (locationLower.contains("usa") || locationLower.contains("united states") ||
                locationLower.contains("new york") || locationLower.contains("california")) {
            return "USA";
        } else if (locationLower.contains("uk") || locationLower.contains("united kingdom") ||
                locationLower.contains("london")) {
            return "UK";
        } else if (locationLower.contains("singapore")) {
            return "Singapore";
        }

        return "Global";
    }
}