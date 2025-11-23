package com.hirebotx.service.impl;

import com.hirebotx.entities.*;
import com.hirebotx.repositories.TalentPoolRepository;
import com.hirebotx.repositories.TalentPoolCandidateRepository;
import com.hirebotx.repositories.CandidateRepository;
import com.hirebotx.service.TalentPoolService;
import com.hirebotx.service.AIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TalentPoolServiceImpl implements TalentPoolService {

    private final TalentPoolRepository talentPoolRepository;
    private final TalentPoolCandidateRepository talentPoolCandidateRepository;
    private final CandidateRepository candidateRepository;
    private final AIService aiService;

    @Override
    @Transactional
    public TalentPool createTalentPool(TalentPool talentPool, User user) {
        // Set default values
        if (talentPool.getMaxCandidates() == null) {
            talentPool.setMaxCandidates(100);
        }
        if (talentPool.getMinMatchScore() == null) {
            talentPool.setMinMatchScore(80.0);
        }
        if (talentPool.getIsActive() == null) {
            talentPool.setIsActive(true);
        }
        if (talentPool.getAutoRefresh() == null) {
            talentPool.setAutoRefresh(true);
        }
        if (talentPool.getStatus() == null) {
            talentPool.setStatus(TalentPool.TalentPoolStatus.DRAFT);
        }

        TalentPool savedTalentPool = talentPoolRepository.save(talentPool);
        log.info("Talent pool created: {} by user: {}", savedTalentPool.getName(), user.getEmail());

        return savedTalentPool;
    }

    @Override
    @Transactional
    public TalentPool updateTalentPool(Long talentPoolId, TalentPool talentPoolDetails, User user) {
        TalentPool talentPool = getTalentPoolById(talentPoolId);

        talentPool.setName(talentPoolDetails.getName());
        talentPool.setDescription(talentPoolDetails.getDescription());
        talentPool.setSkills(talentPoolDetails.getSkills());
        talentPool.setExperienceLevel(talentPoolDetails.getExperienceLevel());
        talentPool.setLocation(talentPoolDetails.getLocation());
        talentPool.setCountry(talentPoolDetails.getCountry());
        talentPool.setMinMatchScore(talentPoolDetails.getMinMatchScore());
        talentPool.setMaxCandidates(talentPoolDetails.getMaxCandidates());
        talentPool.setIsActive(talentPoolDetails.getIsActive());
        talentPool.setAutoRefresh(talentPoolDetails.getAutoRefresh());
        talentPool.setStatus(talentPoolDetails.getStatus());

        TalentPool updatedTalentPool = talentPoolRepository.save(talentPool);
        log.info("Talent pool updated: {}", updatedTalentPool.getName());

        return updatedTalentPool;
    }

    @Override
    @Transactional
    public void deleteTalentPool(Long talentPoolId, User user) {
        TalentPool talentPool = getTalentPoolById(talentPoolId);
        talentPoolRepository.delete(talentPool);
        log.info("Talent pool deleted: {} by user: {}", talentPool.getName(), user.getEmail());
    }

    @Override
    public TalentPool getTalentPoolById(Long talentPoolId) {
        return talentPoolRepository.findById(talentPoolId)
                .orElseThrow(() -> new RuntimeException("Talent pool not found with id: " + talentPoolId));
    }

    @Override
    public Page<TalentPool> getUserTalentPools(Long userId, Pageable pageable) {
        // Since TalentPool doesn't have a direct user relationship yet,
        // return all talent pools with pagination
        // You can add user relationship to TalentPool entity later

        // For now, get all talent pools and manually paginate
        List<TalentPool> allTalentPools = talentPoolRepository.findAll();

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allTalentPools.size());

        if (start > allTalentPools.size()) {
            return new PageImpl<>(List.of(), pageable, allTalentPools.size());
        }

        List<TalentPool> pageContent = allTalentPools.subList(start, end);
        return new PageImpl<>(pageContent, pageable, allTalentPools.size());
    }

    @Override
    public List<TalentPool> searchTalentPools(String search, String country, Pageable pageable) {
        // Use the repository search method that returns Page
        Page<TalentPool> pageResult = talentPoolRepository.searchTalentPools(search, country, pageable);
        return pageResult.getContent();
    }

    @Override
    @Transactional
    public void addCandidateToTalentPool(Long talentPoolId, Long candidateId, Double matchScore, String matchReason) {
        TalentPool talentPool = getTalentPoolById(talentPoolId);
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new RuntimeException("Candidate not found"));

        // Check if candidate already exists in pool
        if (talentPoolCandidateRepository.existsInTalentPool(talentPoolId, candidateId)) {
            throw new RuntimeException("Candidate already exists in talent pool");
        }

        // Check pool capacity
        if (talentPool.getCandidateCount() >= talentPool.getMaxCandidates()) {
            throw new RuntimeException("Talent pool has reached maximum capacity");
        }

        TalentPoolCandidate poolCandidate = TalentPoolCandidate.builder()
                .talentPool(talentPool)
                .candidate(candidate)
                .matchScore(matchScore)
                .matchReason(matchReason)
                .source(TalentPoolCandidate.CandidateSource.AI_DISCOVERED)
                .isAvailable(true)
                .contactCount(0)
                .build();

        talentPoolCandidateRepository.save(poolCandidate);

        // Update candidate count
        talentPool.setCandidateCount(talentPool.getCandidateCount() + 1);
        talentPoolRepository.save(talentPool);

        log.info("Candidate {} added to talent pool {} with match score {}",
                candidate.getEmail(), talentPool.getName(), matchScore);
    }

    @Override
    @Transactional
    public void removeCandidateFromTalentPool(Long talentPoolId, Long candidateId) {
        TalentPoolCandidate poolCandidate = talentPoolCandidateRepository
                .findByTalentPoolIdAndCandidateId(talentPoolId, candidateId)
                .orElseThrow(() -> new RuntimeException("Candidate not found in talent pool"));

        talentPoolCandidateRepository.delete(poolCandidate);

        // Update candidate count
        TalentPool talentPool = getTalentPoolById(talentPoolId);
        if (talentPool.getCandidateCount() > 0) {
            talentPool.setCandidateCount(talentPool.getCandidateCount() - 1);
            talentPoolRepository.save(talentPool);
        }

        log.info("Candidate {} removed from talent pool {}", candidateId, talentPoolId);
    }

    @Override
    public Page<TalentPoolCandidate> getTalentPoolCandidates(Long talentPoolId, Pageable pageable) {
        return talentPoolCandidateRepository.findByTalentPoolId(talentPoolId, pageable);
    }

    @Override
    @Transactional
    public void refreshTalentPool(Long talentPoolId) {
        TalentPool talentPool = getTalentPoolById(talentPoolId);

        if (!talentPool.getAutoRefresh()) {
            log.info("Auto-refresh is disabled for talent pool: {}", talentPool.getName());
            return;
        }

        // Find new candidates matching the talent pool criteria
        List<Candidate> matchingCandidates = findCandidatesForTalentPool(talentPool);

        int addedCount = 0;
        for (Candidate candidate : matchingCandidates) {
            if (talentPool.getCandidateCount() >= talentPool.getMaxCandidates()) {
                log.warn("Talent pool {} reached maximum capacity during refresh", talentPool.getName());
                break;
            }

            // Check if candidate already in pool
            if (!talentPoolCandidateRepository.existsInTalentPool(talentPoolId, candidate.getId())) {
                double matchScore = calculateCandidateMatchScore(candidate, talentPool);

                if (matchScore >= talentPool.getMinMatchScore()) {
                    addCandidateToTalentPool(talentPoolId, candidate.getId(), matchScore,
                            "Auto-refresh match based on talent pool criteria");
                    addedCount++;
                }
            }
        }

        log.info("Talent pool {} refreshed. Added {} new candidates", talentPool.getName(), addedCount);
    }

    @Override
    public Map<String, Object> getTalentPoolStats(Long talentPoolId) {
        TalentPool talentPool = getTalentPoolById(talentPoolId);
        Map<String, Object> stats = new HashMap<>();

        // Basic stats
        stats.put("totalCandidates", talentPool.getCandidateCount());
        stats.put("maxCapacity", talentPool.getMaxCandidates());
        stats.put("utilization", String.format("%.1f%%",
                (talentPool.getCandidateCount() * 100.0 / talentPool.getMaxCandidates())));

        // Match score statistics
        Object[] matchStats = talentPoolCandidateRepository.getTalentPoolMatchStatistics(talentPoolId);
        if (matchStats != null && matchStats.length >= 4) {
            stats.put("avgMatchScore", matchStats[0]);
            stats.put("maxMatchScore", matchStats[1]);
            stats.put("minMatchScore", matchStats[2]);
            stats.put("totalCandidatesDb", matchStats[3]);
        }

        // Availability stats
        Long availableCount = talentPoolCandidateRepository.countCandidatesByAvailability(talentPoolId, true);
        stats.put("availableCandidates", availableCount != null ? availableCount : 0);

        double availablePercentage = talentPool.getCandidateCount() > 0 ?
                ((availableCount != null ? availableCount : 0) * 100.0 / talentPool.getCandidateCount()) : 0.0;
        stats.put("availablePercentage", String.format("%.1f%%", availablePercentage));

        // Source distribution
        List<TalentPoolCandidate> poolCandidates = talentPoolCandidateRepository.findByTalentPoolId(talentPoolId);
        Map<String, Long> sourceDistribution = poolCandidates.stream()
                .collect(Collectors.groupingBy(
                        candidate -> candidate.getSource().name(),
                        Collectors.counting()
                ));
        stats.put("sourceDistribution", sourceDistribution);

        // Talent pool info
        stats.put("talentPoolName", talentPool.getName());
        stats.put("status", talentPool.getStatus());
        stats.put("isActive", talentPool.getIsActive());
        stats.put("autoRefresh", talentPool.getAutoRefresh());

        return stats;
    }

    @Override
    public List<Candidate> findCandidatesForTalentPool(TalentPool talentPool) {
        // Build search criteria from talent pool
        String skills = talentPool.getSkillsString();
        String location = talentPool.getLocation();
        String country = talentPool.getCountry();

        List<Candidate> potentialCandidates;

        if (country != null && skills != null) {
            // Search by country and skills
            potentialCandidates = candidateRepository.findByCountryAndSkills(country, skills);
        } else if (skills != null) {
            // Search by skills only
            potentialCandidates = candidateRepository.findBySkill(skills);
        } else if (country != null) {
            // Search by country only
            potentialCandidates = candidateRepository.findByCountry(country);
        } else {
            // Get all available candidates
            potentialCandidates = candidateRepository.findAvailableCandidates();
        }

        return potentialCandidates.stream()
                .filter(candidate -> {
                    // Additional filtering based on experience level
                    if (talentPool.getExperienceLevel() != null &&
                            talentPool.getExperienceLevel() != TalentPool.ExperienceLevel.ANY) {
                        return candidate.getExperienceLevel() != null &&
                                candidate.getExperienceLevel().name().equals(talentPool.getExperienceLevel().name());
                    }
                    return true;
                })
                .filter(candidate -> candidate.isAvailable())
                .collect(Collectors.toList());
    }

    // Private helper methods
    private double calculateCandidateMatchScore(Candidate candidate, TalentPool talentPool) {
        double score = 0.0;

        // Skills match
        if (talentPool.getSkills() != null && !talentPool.getSkills().isEmpty()) {
            double skillsMatch = calculateSkillsMatch(candidate, talentPool);
            score += skillsMatch * 0.6;
        }

        // Experience match
        if (talentPool.getExperienceLevel() != null &&
                talentPool.getExperienceLevel() != TalentPool.ExperienceLevel.ANY) {
            double experienceMatch = calculateExperienceMatch(candidate, talentPool);
            score += experienceMatch * 0.3;
        }

        // Location match
        if (talentPool.getLocation() != null) {
            double locationMatch = calculateLocationMatch(candidate, talentPool);
            score += locationMatch * 0.1;
        }

        return score;
    }

    private double calculateSkillsMatch(Candidate candidate, TalentPool talentPool) {
        if (candidate.getSkills() == null || talentPool.getSkills().isEmpty()) {
            return 0.0;
        }

        List<String> candidateSkills = candidate.getSkillsList();
        long matchedSkills = talentPool.getSkills().stream()
                .filter(poolSkill -> candidateSkills.stream()
                        .anyMatch(candidateSkill ->
                                candidateSkill.toLowerCase().contains(poolSkill.toLowerCase()) ||
                                        poolSkill.toLowerCase().contains(candidateSkill.toLowerCase())))
                .count();

        return talentPool.getSkills().isEmpty() ? 100.0 : (matchedSkills * 100.0 / talentPool.getSkills().size());
    }

    private double calculateExperienceMatch(Candidate candidate, TalentPool talentPool) {
        if (candidate.getExperienceLevel() == null) {
            return 0.0;
        }

        // Simple experience level matching
        return candidate.getExperienceLevel().name().equals(talentPool.getExperienceLevel().name()) ? 100.0 : 50.0;
    }

    private double calculateLocationMatch(Candidate candidate, TalentPool talentPool) {
        if (candidate.getLocation() == null || talentPool.getLocation() == null) {
            return 50.0;
        }

        String candidateLocation = candidate.getLocation().toLowerCase();
        String poolLocation = talentPool.getLocation().toLowerCase();

        if (candidateLocation.contains(poolLocation) || poolLocation.contains(candidateLocation)) {
            return 100.0;
        }

        return 25.0;
    }

    // Additional helper methods
    public List<TalentPool> getActiveTalentPools() {
        return talentPoolRepository.findByIsActiveTrue();
    }

    public List<TalentPool> getTalentPoolsByCountry(String country) {
        return talentPoolRepository.findByCountry(country);
    }

    public List<TalentPool> getAutoRefreshTalentPools() {
        return talentPoolRepository.findByAutoRefreshTrueAndIsActiveTrue();
    }
}