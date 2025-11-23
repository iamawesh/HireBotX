package com.hirebotx.controller;

import com.hirebotx.dto.request.CreateCampaignRequest;
import com.hirebotx.dto.response.ApiResponse;
import com.hirebotx.dto.response.CampaignResponse;
import com.hirebotx.entities.AutomatedCampaign;
import com.hirebotx.entities.User;
import com.hirebotx.service.AutomatedCampaignService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/campaigns")
@RequiredArgsConstructor
public class CampaignController {

    private final AutomatedCampaignService campaignService;

    @PostMapping
    public ResponseEntity<?> createCampaign(@Valid @RequestBody CreateCampaignRequest request,
                                            @AuthenticationPrincipal User user) {
        try {
            AutomatedCampaign campaign = AutomatedCampaign.builder()
                    .name(request.getName())
                    .status(request.getStatus())
                    .contactMethods(request.getContactMethods())
                    .maxDailyContacts(request.getMaxDailyContacts())
                    .minMatchScore(request.getMinMatchScore())
                    .autoSendEnabled(request.getAutoSendEnabled())
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())
                    .build();

            // Set job (you'll need to fetch the job by ID)
            // campaign.setJob(jobService.getJobById(request.getJobId()));

            AutomatedCampaign createdCampaign = campaignService.createCampaign(campaign, user);
            return ResponseEntity.ok(new CampaignResponse(true, "Campaign created successfully", createdCampaign));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to create campaign: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getUserCampaigns(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        try {
            Sort sort = sortDirection.equalsIgnoreCase("desc") ?
                    Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<AutomatedCampaign> campaigns = campaignService.getUserCampaigns(user.getId(), pageable);
            List<CampaignResponse> campaignResponses = campaigns.getContent().stream()
                    .map(campaign -> new CampaignResponse(true, "Success", campaign))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Campaigns fetched successfully",
                    "data", campaignResponses,
                    "total", campaigns.getTotalElements(),
                    "page", campaigns.getNumber(),
                    "totalPages", campaigns.getTotalPages()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch campaigns: " + e.getMessage()));
        }
    }

    @PostMapping("/{campaignId}/start")
    public ResponseEntity<?> startCampaign(@PathVariable Long campaignId) {
        try {
            campaignService.startCampaign(campaignId);
            return ResponseEntity.ok(new ApiResponse(true, "Campaign started successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to start campaign: " + e.getMessage()));
        }
    }

    @PostMapping("/{campaignId}/pause")
    public ResponseEntity<?> pauseCampaign(@PathVariable Long campaignId) {
        try {
            campaignService.pauseCampaign(campaignId);
            return ResponseEntity.ok(new ApiResponse(true, "Campaign paused successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to pause campaign: " + e.getMessage()));
        }
    }

    @PostMapping("/{campaignId}/stop")
    public ResponseEntity<?> stopCampaign(@PathVariable Long campaignId) {
        try {
            campaignService.stopCampaign(campaignId);
            return ResponseEntity.ok(new ApiResponse(true, "Campaign stopped successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to stop campaign: " + e.getMessage()));
        }
    }

    @GetMapping("/{campaignId}/stats")
    public ResponseEntity<?> getCampaignStats(@PathVariable Long campaignId) {
        try {
            Map<String, Object> stats = campaignService.getCampaignStats(campaignId);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Campaign stats fetched successfully",
                    "data", stats
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch campaign stats: " + e.getMessage()));
        }
    }
}
