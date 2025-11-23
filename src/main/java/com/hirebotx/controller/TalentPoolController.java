package com.hirebotx.controller;

import com.hirebotx.dto.request.CreateTalentPoolRequest;
import com.hirebotx.dto.response.ApiResponse;
import com.hirebotx.dto.response.TalentPoolResponse;
import com.hirebotx.entities.TalentPool;
import com.hirebotx.entities.User;
import com.hirebotx.service.TalentPoolService;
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
@RequestMapping("/api/talent-pools")
@RequiredArgsConstructor
public class TalentPoolController {

    private final TalentPoolService talentPoolService;

    @PostMapping
    public ResponseEntity<?> createTalentPool(@Valid @RequestBody CreateTalentPoolRequest request,
                                              @AuthenticationPrincipal User user) {
        try {
            TalentPool talentPool = TalentPool.builder()
                    .name(request.getName())
                    .description(request.getDescription())
                    .skills(request.getSkills())
                    .experienceLevel(request.getExperienceLevel())
                    .location(request.getLocation())
                    .country(request.getCountry())
                    .minMatchScore(request.getMinMatchScore())
                    .maxCandidates(request.getMaxCandidates())
                    .isActive(request.getIsActive())
                    .autoRefresh(request.getAutoRefresh())
                    .status(request.getStatus())
                    .build();

            TalentPool createdTalentPool = talentPoolService.createTalentPool(talentPool, user);
            return ResponseEntity.ok(new TalentPoolResponse(true, "Talent pool created successfully", createdTalentPool));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to create talent pool: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getUserTalentPools(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        try {
            Sort sort = sortDirection.equalsIgnoreCase("desc") ?
                    Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<TalentPool> talentPools = talentPoolService.getUserTalentPools(user.getId(), pageable);
            List<TalentPoolResponse> talentPoolResponses = talentPools.getContent().stream()
                    .map(talentPool -> new TalentPoolResponse(true, "Success", talentPool))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Talent pools fetched successfully",
                    "data", talentPoolResponses,
                    "total", talentPools.getTotalElements(),
                    "page", talentPools.getNumber(),
                    "totalPages", talentPools.getTotalPages()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch talent pools: " + e.getMessage()));
        }
    }

    @PostMapping("/{talentPoolId}/refresh")
    public ResponseEntity<?> refreshTalentPool(@PathVariable Long talentPoolId) {
        try {
            talentPoolService.refreshTalentPool(talentPoolId);
            return ResponseEntity.ok(new ApiResponse(true, "Talent pool refreshed successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to refresh talent pool: " + e.getMessage()));
        }
    }

    @GetMapping("/{talentPoolId}/stats")
    public ResponseEntity<?> getTalentPoolStats(@PathVariable Long talentPoolId) {
        try {
            Map<String, Object> stats = talentPoolService.getTalentPoolStats(talentPoolId);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Talent pool stats fetched successfully",
                    "data", stats
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch talent pool stats: " + e.getMessage()));
        }
    }

    @PostMapping("/{talentPoolId}/candidates/{candidateId}")
    public ResponseEntity<?> addCandidateToTalentPool(
            @PathVariable Long talentPoolId,
            @PathVariable Long candidateId,
            @RequestParam(defaultValue = "80.0") Double matchScore,
            @RequestParam(defaultValue = "AI match") String matchReason) {
        try {
            talentPoolService.addCandidateToTalentPool(talentPoolId, candidateId, matchScore, matchReason);
            return ResponseEntity.ok(new ApiResponse(true, "Candidate added to talent pool successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to add candidate to talent pool: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{talentPoolId}/candidates/{candidateId}")
    public ResponseEntity<?> removeCandidateFromTalentPool(
            @PathVariable Long talentPoolId,
            @PathVariable Long candidateId) {
        try {
            talentPoolService.removeCandidateFromTalentPool(talentPoolId, candidateId);
            return ResponseEntity.ok(new ApiResponse(true, "Candidate removed from talent pool successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to remove candidate from talent pool: " + e.getMessage()));
        }
    }
}