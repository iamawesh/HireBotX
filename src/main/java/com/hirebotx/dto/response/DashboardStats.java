package com.hirebotx.dto.response;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DashboardStats {

    private boolean success;
    private String message;
    private DashboardData data;

    public DashboardStats(boolean success, String message, Map<String, Object> stats) {
        this.success = success;
        this.message = message;
        this.data = new DashboardData(stats);
    }

    @Data
    public static class DashboardData {
        private Long totalJobs;
        private Long totalCandidates;
        private Long totalApplications;
        private Long activeCampaigns;
        private Map<String, Long> applicationStatus;
        private List<Map<String, Object>> recentActivities;
        private List<Map<String, Object>> platformPerformance;
        private Map<String, Object> responseRates;
        private Map<String, Long> candidateSources;

        public DashboardData(Map<String, Object> stats) {
            this.totalJobs = (Long) stats.get("totalJobs");
            this.totalCandidates = (Long) stats.get("totalCandidates");
            this.totalApplications = (Long) stats.get("totalApplications");
            this.activeCampaigns = (Long) stats.get("activeCampaigns");
            this.applicationStatus = (Map<String, Long>) stats.get("applicationStatus");
            this.recentActivities = (List<Map<String, Object>>) stats.get("recentActivities");
            this.platformPerformance = (List<Map<String, Object>>) stats.get("platformPerformance");
            this.responseRates = (Map<String, Object>) stats.get("responseRates");
            this.candidateSources = (Map<String, Long>) stats.get("candidateSources");
        }
    }
}