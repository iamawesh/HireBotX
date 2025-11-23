package com.hirebotx.controller;

import com.hirebotx.dto.response.ApiResponse;
import com.hirebotx.entities.Candidate;
import com.hirebotx.entities.User;
import com.hirebotx.service.CandidateService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/candidates")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;

    @GetMapping
    public ResponseEntity<?> searchCandidates(
            @RequestParam(required = false) String skills,
            @RequestParam(required = false) String experienceLevel,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(required = false) Integer maxExperience,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        try {
            Sort sort = sortDirection.equalsIgnoreCase("desc") ?
                    Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<Candidate> candidates = candidateService.searchCandidates(
                    skills, experienceLevel, location, minExperience, maxExperience, pageable);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Candidates fetched successfully",
                    "data", candidates.getContent(),
                    "total", candidates.getTotalElements(),
                    "page", candidates.getNumber(),
                    "totalPages", candidates.getTotalPages()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to search candidates: " + e.getMessage()));
        }
    }

    @GetMapping("/{candidateId}")
    public ResponseEntity<?> getCandidateById(@PathVariable Long candidateId) {
        try {
            Candidate candidate = candidateService.getCandidateById(candidateId);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Candidate fetched successfully",
                    "data", candidate
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Candidate not found: " + e.getMessage()));
        }
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<?> getCandidateByEmail(@PathVariable String email) {
        try {
            Candidate candidate = candidateService.getCandidateByEmail(email);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Candidate fetched successfully",
                    "data", candidate
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Candidate not found: " + e.getMessage()));
        }
    }

    @PostMapping("/{candidateId}/shortlist/{jobId}")
    public ResponseEntity<?> shortlistCandidate(@PathVariable Long candidateId,
                                                @PathVariable Long jobId) {
        try {
            candidateService.shortlistCandidate(candidateId, jobId);
            return ResponseEntity.ok(new ApiResponse(true, "Candidate shortlisted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to shortlist candidate: " + e.getMessage()));
        }
    }

    @PostMapping("/{candidateId}/reject/{jobId}")
    public ResponseEntity<?> rejectCandidate(@PathVariable Long candidateId,
                                             @PathVariable Long jobId) {
        try {
            candidateService.rejectCandidate(candidateId, jobId);
            return ResponseEntity.ok(new ApiResponse(true, "Candidate rejected successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to reject candidate: " + e.getMessage()));
        }
    }

    @PostMapping("/{candidateId}/interview/{jobId}")
    public ResponseEntity<?> scheduleInterview(@PathVariable Long candidateId,
                                               @PathVariable Long jobId) {
        try {
            candidateService.scheduleInterview(candidateId, jobId);
            return ResponseEntity.ok(new ApiResponse(true, "Interview scheduled successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to schedule interview: " + e.getMessage()));
        }
    }

    @PostMapping("/{candidateId}/respond")
    public ResponseEntity<?> markCandidateResponded(
            @PathVariable Long candidateId,
            @RequestParam boolean interested,
            @RequestParam(required = false) String notes) {
        try {
            candidateService.markCandidateResponded(candidateId, interested, notes);
            return ResponseEntity.ok(new ApiResponse(true,
                    "Candidate marked as " + (interested ? "interested" : "not interested")));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to update candidate response: " + e.getMessage()));
        }
    }

    @GetMapping("/available")
    public ResponseEntity<?> getAvailableCandidates() {
        try {
            List<Candidate> candidates = candidateService.getAvailableCandidates();
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Available candidates fetched successfully",
                    "data", candidates
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch available candidates: " + e.getMessage()));
        }
    }

    @GetMapping("/country/{country}")
    public ResponseEntity<?> getCandidatesByCountry(@PathVariable String country) {
        try {
            List<Candidate> candidates = candidateService.getCandidatesByCountry(country);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Candidates fetched successfully",
                    "data", candidates
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch candidates by country: " + e.getMessage()));
        }
    }

    @PostMapping("/detect-countries")
    public ResponseEntity<?> detectAndUpdateCandidateCountries() {
        try {
            candidateService.detectAndUpdateCandidateCountries();
            return ResponseEntity.ok(new ApiResponse(true, "Candidate countries detected and updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to detect candidate countries: " + e.getMessage()));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getCandidateStats() {
        try {
            Long totalCandidates = candidateService.getTotalCandidatesCount();
            List<Object[]> statusStats = candidateService.getCandidateStatusStats();
            List<Object[]> countryStats = candidateService.getCandidateCountByCountry();

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Candidate statistics fetched successfully",
                    "data", Map.of(
                            "totalCandidates", totalCandidates,
                            "statusDistribution", statusStats,
                            "countryDistribution", countryStats
                    )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch candidate statistics: " + e.getMessage()));
        }
    }
}