package com.hirebotx.service.impl;

import com.hirebotx.entities.*;
import com.hirebotx.repositories.*;
import com.hirebotx.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final JobRepository jobRepository;
    private final CandidateRepository candidateRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final AutomatedCampaignRepository automatedCampaignRepository;
    private final UserRepository userRepository;

    @Override
    public Map<String, Object> getHRDashboardStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        try {
            // Basic counts
            stats.put("totalJobs", jobRepository.countActiveJobsByUser(userId));
            stats.put("totalCandidates", getTotalCandidatesForUser(userId));
            stats.put("totalApplications", jobApplicationRepository.countByUserId(userId));
            stats.put("activeCampaigns", getActiveCampaignsCount(userId));

            // Application status distribution
            stats.put("applicationStatus", getApplicationStatusDistribution(userId));

            // Recent activities
            stats.put("recentActivities", getRecentActivities(userId));

            // Platform performance
            stats.put("platformPerformance", getPlatformPerformanceStats(userId));

            // Response rates
            stats.put("responseRates", calculateResponseRates(userId));

            // Candidate source stats
            stats.put("candidateSources", getCandidateSourceStats(userId));

            log.info("Generated dashboard stats for user: {}", userId);

        } catch (Exception e) {
            log.error("Error generating dashboard stats for user {}: {}", userId, e.getMessage());
            stats.put("error", "Failed to load dashboard statistics");
        }

        return stats;
    }

    @Override
    public Map<String, Object> getCandidateDashboardStats(Long candidateId) {
        Map<String, Object> stats = new HashMap<>();

        try {
            List<JobApplication> applications = jobApplicationRepository.findByCandidateId(candidateId);

            // Application status distribution
            Map<String, Long> statusDistribution = applications.stream()
                    .collect(Collectors.groupingBy(
                            app -> app.getStatus().name(),
                            Collectors.counting()
                    ));

            stats.put("applicationStatus", statusDistribution);
            stats.put("totalApplications", applications.size());

            // Calculate response rate
            long contactedApplications = applications.stream()
                    .filter(app -> app.getContactedAt() != null)
                    .count();

            long respondedApplications = applications.stream()
                    .filter(app -> app.getResponseReceived() != null && app.getResponseReceived())
                    .count();

            double responseRate = contactedApplications > 0 ?
                    (respondedApplications * 100.0 / contactedApplications) : 0.0;

            stats.put("responseRate", String.format("%.1f%%", responseRate));
            stats.put("contactedCount", contactedApplications);
            stats.put("respondedCount", respondedApplications);

            // Recent applications
            List<Map<String, String>> recentApps = applications.stream()
                    .sorted((a1, a2) -> a2.getCreatedAt().compareTo(a1.getCreatedAt()))
                    .limit(5)
                    .map(app -> Map.of(
                            "jobTitle", app.getJob().getTitle(),
                            "company", app.getJob().getCreatedBy().getCompanyName(),
                            "status", app.getStatus().name(),
                            "appliedDate", formatDate(app.getCreatedAt()),
                            "matchScore", app.getMatchScore() != null ? String.format("%.1f%%", app.getMatchScore()) : "N/A"
                    ))
                    .collect(Collectors.toList());

            stats.put("recentApplications", recentApps);

        } catch (Exception e) {
            log.error("Error generating candidate dashboard stats for candidate {}: {}", candidateId, e.getMessage());
            stats.put("error", "Failed to load candidate statistics");
        }

        return stats;
    }

    @Override
    public List<Map<String, Object>> getRecentActivities(Long userId) {
        List<Map<String, Object>> activities = new ArrayList<>();

        try {
            // Get recent jobs created
            Pageable recentLimit = PageRequest.of(0, 3);
            List<Job> recentJobs = jobRepository.findByCreatedById(userId, recentLimit).getContent();

            for (Job job : recentJobs) {
                activities.add(Map.of(
                        "type", "JOB_POSTED",
                        "description", "New job posted: " + job.getTitle(),
                        "timestamp", formatDateTime(job.getCreatedAt()),
                        "icon", "📝",
                        "color", "blue"
                ));
            }

            // Get recent applications with responses
            List<JobApplication> recentApplications = jobApplicationRepository
                    .findApplicationsByDateRange(LocalDateTime.now().minusDays(7), LocalDateTime.now())
                    .stream()
                    .filter(app -> app.getJob().getCreatedBy().getId().equals(userId))
                    .filter(app -> app.getResponseReceived() != null && app.getResponseReceived())
                    .limit(3)
                    .collect(Collectors.toList());

            for (JobApplication app : recentApplications) {
                activities.add(Map.of(
                        "type", "CANDIDATE_RESPONSE",
                        "description", app.getCandidate().getFullName() + " responded to " + app.getJob().getTitle(),
                        "timestamp", formatDateTime(app.getRespondedAt()),
                        "icon", "✅",
                        "color", "green"
                ));
            }

            // Get AI match activities
            List<JobApplication> aiMatches = jobApplicationRepository
                    .findByJobCreatedByIdAndStatus(userId, JobApplication.ApplicationStatus.AI_MATCHED)
                    .stream()
                    .limit(2)
                    .collect(Collectors.toList());

            for (JobApplication app : aiMatches) {
                activities.add(Map.of(
                        "type", "AI_MATCH",
                        "description", "AI found " + app.getCandidate().getFullName() + " for " + app.getJob().getTitle(),
                        "timestamp", formatDateTime(app.getCreatedAt()),
                        "icon", "🤖",
                        "color", "purple"
                ));
            }

            // Sort activities by timestamp (newest first)
            activities.sort((a1, a2) -> {
                String time1 = (String) a1.get("timestamp");
                String time2 = (String) a2.get("timestamp");
                return time2.compareTo(time1);
            });

            // Limit to 10 most recent activities
            if (activities.size() > 10) {
                activities = activities.subList(0, 10);
            }

        } catch (Exception e) {
            log.error("Error fetching recent activities for user {}: {}", userId, e.getMessage());
        }

        return activities;
    }

    @Override
    public Map<String, Long> getApplicationStatusDistribution(Long userId) {
        try {
            List<JobApplication> userApplications = jobApplicationRepository.findByJobCreatedById(userId);

            return userApplications.stream()
                    .collect(Collectors.groupingBy(
                            app -> app.getStatus().name(),
                            Collectors.counting()
                    ));

        } catch (Exception e) {
            log.error("Error getting application status distribution for user {}: {}", userId, e.getMessage());
            return new HashMap<>();
        }
    }

    @Override
    public Map<String, Long> getCandidateSourceStats(Long userId) {
        try {
            List<Candidate> userCandidates = getCandidatesForUser(userId);

            return userCandidates.stream()
                    .collect(Collectors.groupingBy(
                            candidate -> candidate.getSource() != null ? candidate.getSource().name() : "UNKNOWN",
                            Collectors.counting()
                    ));

        } catch (Exception e) {
            log.error("Error getting candidate source stats for user {}: {}", userId, e.getMessage());
            return new HashMap<>();
        }
    }

    @Override
    public List<Map<String, Object>> getPlatformPerformanceStats(Long userId) {
        List<Map<String, Object>> platformStats = new ArrayList<>();

        try {
            // This would typically come from JobPlatformIntegrationRepository
            // For now, we'll create sample data
            platformStats.add(createPlatformStat("LinkedIn", 45, 68, 8.2));
            platformStats.add(createPlatformStat("Naukri", 32, 72, 7.8));
            platformStats.add(createPlatformStat("Indeed", 28, 61, 7.5));
            platformStats.add(createPlatformStat("JobStreet", 15, 75, 8.0));
            platformStats.add(createPlatformStat("Bayt", 12, 65, 7.2));

        } catch (Exception e) {
            log.error("Error getting platform performance stats: {}", e.getMessage());
        }

        return platformStats;
    }

    // Private helper methods
    private Long getTotalCandidatesForUser(Long userId) {
        return (long) getCandidatesForUser(userId).size();
    }

    private List<Candidate> getCandidatesForUser(Long userId) {
        // Get all candidates associated with user's job applications
        List<JobApplication> userApplications = jobApplicationRepository.findByJobCreatedById(userId);
        return userApplications.stream()
                .map(JobApplication::getCandidate)
                .distinct()
                .collect(Collectors.toList());
    }

    private Long getActiveCampaignsCount(Long userId) {
        try {
            List<AutomatedCampaign> userCampaigns = automatedCampaignRepository.findByUserId(userId, PageRequest.of(0, 100))
                    .getContent();

            return userCampaigns.stream()
                    .filter(campaign -> campaign.getStatus() == AutomatedCampaign.CampaignStatus.ACTIVE)
                    .count();

        } catch (Exception e) {
            log.error("Error getting active campaigns count for user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }

    private Map<String, Object> calculateResponseRates(Long userId) {
        Map<String, Object> responseRates = new HashMap<>();

        try {
            List<JobApplication> userApplications = jobApplicationRepository.findByJobCreatedById(userId);

            long totalContacted = userApplications.stream()
                    .filter(app -> app.getContactedAt() != null)
                    .count();

            long totalResponded = userApplications.stream()
                    .filter(app -> app.getResponseReceived() != null && app.getResponseReceived())
                    .count();

            double responseRate = totalContacted > 0 ? (totalResponded * 100.0 / totalContacted) : 0.0;

            responseRates.put("overallResponseRate", String.format("%.1f%%", responseRate));
            responseRates.put("totalContacted", totalContacted);
            responseRates.put("totalResponded", totalResponded);
            responseRates.put("responseRateValue", responseRate);

        } catch (Exception e) {
            log.error("Error calculating response rates for user {}: {}", userId, e.getMessage());
            responseRates.put("overallResponseRate", "0%");
            responseRates.put("totalContacted", 0);
            responseRates.put("totalResponded", 0);
            responseRates.put("responseRateValue", 0.0);
        }

        return responseRates;
    }

    private Map<String, Object> createPlatformStat(String platform, int applications, int responseRate, double qualityScore) {
        return Map.of(
                "platform", platform,
                "applications", applications,
                "responseRate", responseRate + "%",
                "qualityScore", String.format("%.1f/10", qualityScore),
                "responseRateValue", responseRate,
                "qualityScoreValue", qualityScore
        );
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "Unknown";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
        return dateTime.format(formatter);
    }

    private String formatDate(LocalDateTime dateTime) {
        if (dateTime == null) return "Unknown";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
        return dateTime.format(formatter);
    }
}