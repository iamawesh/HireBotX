package com.hirebotx.controller;

import com.hirebotx.dto.response.ApiResponse;
import com.hirebotx.entities.User;
import com.hirebotx.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/hr")
    public ResponseEntity<?> getHRDashboard(@AuthenticationPrincipal User user) {
        try {
            Map<String, Object> stats = dashboardService.getHRDashboardStats(user.getId());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Dashboard data fetched successfully",
                    "data", stats
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch dashboard data: " + e.getMessage()));
        }
    }

    @GetMapping("/candidate/{candidateId}")
    public ResponseEntity<?> getCandidateDashboard(@PathVariable Long candidateId) {
        try {
            Map<String, Object> stats = dashboardService.getCandidateDashboardStats(candidateId);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Candidate dashboard data fetched successfully",
                    "data", stats
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch candidate dashboard: " + e.getMessage()));
        }
    }

    @GetMapping("/activities")
    public ResponseEntity<?> getRecentActivities(@AuthenticationPrincipal User user) {
        try {
            var activities = dashboardService.getRecentActivities(user.getId());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Recent activities fetched successfully",
                    "data", activities
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch recent activities: " + e.getMessage()));
        }
    }

    @GetMapping("/application-stats")
    public ResponseEntity<?> getApplicationStats(@AuthenticationPrincipal User user) {
        try {
            var statusDistribution = dashboardService.getApplicationStatusDistribution(user.getId());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Application statistics fetched successfully",
                    "data", statusDistribution
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch application statistics: " + e.getMessage()));
        }
    }

    @GetMapping("/platform-performance")
    public ResponseEntity<?> getPlatformPerformance(@AuthenticationPrincipal User user) {
        try {
            var platformStats = dashboardService.getPlatformPerformanceStats(user.getId());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Platform performance data fetched successfully",
                    "data", platformStats
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch platform performance: " + e.getMessage()));
        }
    }
}