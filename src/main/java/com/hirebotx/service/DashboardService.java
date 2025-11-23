package com.hirebotx.service;

import java.util.List;
import java.util.Map;

public interface DashboardService {

    Map<String, Object> getHRDashboardStats(Long userId);

    Map<String, Object> getCandidateDashboardStats(Long candidateId);

    List<Map<String, Object>> getRecentActivities(Long userId);

    Map<String, Long> getApplicationStatusDistribution(Long userId);

    Map<String, Long> getCandidateSourceStats(Long userId);

    List<Map<String, Object>> getPlatformPerformanceStats(Long userId);
}
