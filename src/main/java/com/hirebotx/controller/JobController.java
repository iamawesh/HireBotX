package com.hirebotx.controller;

import com.hirebotx.dto.request.CreateJobRequest;
import com.hirebotx.dto.response.ApiResponse;
import com.hirebotx.dto.response.JobResponse;
import com.hirebotx.entities.Job;
import com.hirebotx.entities.User;
import com.hirebotx.service.JobService;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<?> createJob(@Valid @RequestBody CreateJobRequest request,
                                       @AuthenticationPrincipal User user) {
        try {
            Job job = Job.builder()
                    .title(request.getTitle())
                    .description(request.getDescription())
                    .requiredSkills(request.getRequiredSkills())
                    .experienceLevel(request.getExperienceLevel())
                    .location(request.getLocation())
                    .employmentType(request.getEmploymentType())
                    .minSalary(request.getMinSalary())
                    .maxSalary(request.getMaxSalary())
                    .currency(request.getCurrency())
                    .nationalityPreference(request.getNationalityPreference())
                    .educationRequirements(request.getEducationRequirements())
                    .selectedPlatforms(request.getSelectedPlatforms())
                    .autoPlatformSelection(request.getAutoPlatformSelection())
                    .build();

            Job createdJob = jobService.createJob(job, user);
            return ResponseEntity.ok(new JobResponse(true, "Job created successfully", createdJob));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to create job: " + e.getMessage()));
        }
    }

    @PutMapping("/{jobId}")
    public ResponseEntity<?> updateJob(@PathVariable Long jobId,
                                       @Valid @RequestBody CreateJobRequest request,
                                       @AuthenticationPrincipal User user) {
        try {
            Job jobDetails = Job.builder()
                    .title(request.getTitle())
                    .description(request.getDescription())
                    .requiredSkills(request.getRequiredSkills())
                    .experienceLevel(request.getExperienceLevel())
                    .location(request.getLocation())
                    .employmentType(request.getEmploymentType())
                    .minSalary(request.getMinSalary())
                    .maxSalary(request.getMaxSalary())
                    .currency(request.getCurrency())
                    .nationalityPreference(request.getNationalityPreference())
                    .educationRequirements(request.getEducationRequirements())
                    .selectedPlatforms(request.getSelectedPlatforms())
                    .autoPlatformSelection(request.getAutoPlatformSelection())
                    .build();

            Job updatedJob = jobService.updateJob(jobId, jobDetails, user);
            return ResponseEntity.ok(new JobResponse(true, "Job updated successfully", updatedJob));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to update job: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getUserJobs(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        try {
            Sort sort = sortDirection.equalsIgnoreCase("desc") ?
                    Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<Job> jobs = jobService.getUserJobs(user.getId(), pageable);
            List<JobResponse> jobResponses = jobs.getContent().stream()
                    .map(job -> new JobResponse(true, "Success", job))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(jobResponses);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch jobs: " + e.getMessage()));
        }
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<?> getJobById(@PathVariable Long jobId) {
        try {
            Job job = jobService.getJobById(jobId);
            return ResponseEntity.ok(new JobResponse(true, "Success", job));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Job not found: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<?> deleteJob(@PathVariable Long jobId,
                                       @AuthenticationPrincipal User user) {
        try {
            jobService.deleteJob(jobId, user);
            return ResponseEntity.ok(new ApiResponse(true, "Job deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to delete job: " + e.getMessage()));
        }
    }

    @PostMapping("/{jobId}/ai-search")
    public ResponseEntity<?> triggerAISearch(@PathVariable Long jobId) {
        try {
            jobService.triggerAISearch(jobId);
            return ResponseEntity.ok(new ApiResponse(true, "AI search initiated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to trigger AI search: " + e.getMessage()));
        }
    }

    @GetMapping("/active")
    public ResponseEntity<?> getActiveJobs() {
        try {
            List<Job> activeJobs = jobService.getActiveJobs();
            List<JobResponse> jobResponses = activeJobs.stream()
                    .map(job -> new JobResponse(true, "Success", job))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(jobResponses);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch active jobs: " + e.getMessage()));
        }
    }

    @GetMapping("/country/{country}")
    public ResponseEntity<?> getJobsByCountry(@PathVariable String country) {
        try {
            List<Job> jobs = jobService.getJobsByCountry(country);
            List<JobResponse> jobResponses = jobs.stream()
                    .map(job -> new JobResponse(true, "Success", job))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(jobResponses);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch jobs by country: " + e.getMessage()));
        }
    }
}