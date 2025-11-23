package com.hirebotx.service.impl;

import com.hirebotx.entities.*;
import com.hirebotx.repositories.CandidateRepository;
import com.hirebotx.repositories.JobApplicationRepository;
import com.hirebotx.service.AIService;
import com.hirebotx.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIServiceImpl implements AIService {

    private final CandidateRepository candidateRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public List<Candidate> findMatchingCandidates(Job job) {
        log.info("Starting AI candidate search for job: {}", job.getTitle());

        // Get candidates by skills and location
        List<Candidate> potentialCandidates = candidateRepository.findByCountryAndSkills(
                job.getCountry(), job.getRequiredSkills()
        );

        // Calculate match scores and filter
        List<Candidate> matchedCandidates = potentialCandidates.stream()
                .filter(candidate -> {
                    double score = calculateMatchScore(candidate, job);
                    return score >= 70.0; // Minimum match threshold
                })
                .sorted((c1, c2) -> Double.compare(
                        calculateMatchScore(c2, job),
                        calculateMatchScore(c1, job)
                ))
                .collect(Collectors.toList());

        log.info("Found {} matching candidates for job: {}", matchedCandidates.size(), job.getTitle());
        return matchedCandidates;
    }

    @Override
    public Double calculateMatchScore(Candidate candidate, Job job) {
        double score = 0.0;
        double maxScore = 100.0;

        // Skills match (40%)
        double skillsScore = calculateSkillsMatch(candidate, job);
        score += skillsScore * 0.4;

        // Experience match (30%)
        double experienceScore = calculateExperienceMatch(candidate, job);
        score += experienceScore * 0.3;

        // Location match (20%)
        double locationScore = calculateLocationMatch(candidate, job);
        score += locationScore * 0.2;

        // Other factors (10%)
        double otherScore = calculateOtherFactors(candidate, job);
        score += otherScore * 0.1;

        return Math.min(score, maxScore);
    }

    @Override
    public String generateMatchReason(Candidate candidate, Job job) {
        double score = calculateMatchScore(candidate, job);
        List<String> reasons = new ArrayList<>();

        // Skills match reasoning
        double skillsMatch = calculateSkillsMatch(candidate, job);
        if (skillsMatch > 80) {
            reasons.add("Excellent skills alignment");
        } else if (skillsMatch > 60) {
            reasons.add("Good skills match");
        }

        // Experience reasoning
        if (candidate.getYearsOfExperience() >= getRequiredExperience(job)) {
            reasons.add("Meets experience requirements");
        }

        // Location reasoning
        if (candidate.getLocation() != null && job.getLocation() != null &&
                candidate.getLocation().toLowerCase().contains(job.getLocation().toLowerCase())) {
            reasons.add("Location match");
        }

        return String.format("Match Score: %.1f%% - %s", score,
                reasons.isEmpty() ? "Good overall match" : String.join(", ", reasons));
    }

    @Override
    @Transactional
    public void findAndContactCandidates(Job job) {
        List<Candidate> matchedCandidates = findMatchingCandidates(job);

        for (Candidate candidate : matchedCandidates) {
            try {
                // Create job application
                JobApplication application = JobApplication.builder()
                        .job(job)
                        .candidate(candidate)
                        .matchScore(calculateMatchScore(candidate, job))
                        .matchReason(generateMatchReason(candidate, job))
                        .status(JobApplication.ApplicationStatus.AI_MATCHED)
                        .build();

                jobApplicationRepository.save(application);

                log.info("AI matched candidate {} for job {} with score {}",
                        candidate.getEmail(), job.getTitle(), application.getMatchScore());

                // TODO: Integrate with email service for auto-contact
                // emailService.sendCandidateContactEmail(candidate, job, null);

            } catch (Exception e) {
                log.error("Error processing candidate {} for job {}: {}",
                        candidate.getEmail(), job.getTitle(), e.getMessage());
            }
        }
    }

    @Override
    public List<Candidate> searchCandidatesBySkills(List<String> requiredSkills, String location) {
        // Convert skills list to search string
        String skillsSearch = String.join(",", requiredSkills);
        return candidateRepository.findByCountryAndSkills(location, skillsSearch);
    }

    @Override
    public void analyzeCandidateResume(Candidate candidate) {
        // TODO: Implement resume analysis logic
        // Extract key skills, experience, education from resume text
        log.info("Analyzing resume for candidate: {}", candidate.getEmail());
    }

    @Override
    public List<JobApplication> prioritizeApplications(List<JobApplication> applications) {
        return applications.stream()
                .sorted((a1, a2) -> {
                    // Prioritize by match score, then response status
                    int scoreCompare = Double.compare(a2.getMatchScore(), a1.getMatchScore());
                    if (scoreCompare != 0) return scoreCompare;

                    // Then prioritize responded candidates
                    if (a1.getResponseReceived() && !a2.getResponseReceived()) return -1;
                    if (!a1.getResponseReceived() && a2.getResponseReceived()) return 1;

                    return 0;
                })
                .collect(Collectors.toList());
    }

    // Private helper methods
    private double calculateSkillsMatch(Candidate candidate, Job job) {
        if (candidate.getSkills() == null || job.getRequiredSkills() == null) {
            return 0.0;
        }

        List<String> candidateSkills = candidate.getSkillsList();
        List<String> requiredSkills = job.getSkillsList();

        long matchedSkills = candidateSkills.stream()
                .filter(skill -> requiredSkills.stream()
                        .anyMatch(reqSkill -> reqSkill.toLowerCase().contains(skill.toLowerCase()) ||
                                skill.toLowerCase().contains(reqSkill.toLowerCase())))
                .count();

        return requiredSkills.isEmpty() ? 100.0 : (matchedSkills * 100.0 / requiredSkills.size());
    }

    private double calculateExperienceMatch(Candidate candidate, Job job) {
        Integer candidateExp = candidate.getYearsOfExperience();
        Integer requiredExp = getRequiredExperience(job);

        if (candidateExp == null || requiredExp == null) {
            return 50.0; // Neutral score if data missing
        }

        if (candidateExp >= requiredExp) {
            return 100.0;
        } else {
            return (candidateExp * 100.0 / requiredExp);
        }
    }

    private double calculateLocationMatch(Candidate candidate, Job job) {
        if (candidate.getLocation() == null || job.getLocation() == null) {
            return 50.0;
        }

        String candidateLocation = candidate.getLocation().toLowerCase();
        String jobLocation = job.getLocation().toLowerCase();

        if (candidateLocation.contains(jobLocation) || jobLocation.contains(candidateLocation)) {
            return 100.0;
        } else if (candidate.getCountry() != null && job.getCountry() != null &&
                candidate.getCountry().equals(job.getCountry())) {
            return 75.0;
        }

        return 25.0;
    }

    private double calculateOtherFactors(Candidate candidate, Job job) {
        double score = 50.0; // Base score

        // Resume availability bonus
        if (candidate.hasResume()) {
            score += 20.0;
        }

        // Active candidate bonus
        if (candidate.isAvailable()) {
            score += 15.0;
        }

        // Notice period consideration
        if (candidate.getNoticePeriodDays() != null && candidate.getNoticePeriodDays() <= 30) {
            score += 15.0;
        }

        return Math.min(score, 100.0);
    }

    private Integer getRequiredExperience(Job job) {
        // Map experience level to years
        switch (job.getExperienceLevel()) {
            case ENTRY: return 1;
            case JUNIOR: return 2;
            case MID_LEVEL: return 4;
            case SENIOR: return 6;
            case LEAD: return 8;
            case PRINCIPAL: return 10;
            default: return 3;
        }
    }
}
