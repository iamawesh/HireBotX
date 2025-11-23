package com.hirebotx.service.impl;

import com.hirebotx.entities.Job;
import com.hirebotx.entities.User;
import com.hirebotx.repositories.JobRepository;
import com.hirebotx.service.JobService;
import com.hirebotx.service.AIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final AIService aiService;

    @Override
    @Transactional
    public Job createJob(Job job, User user) {
        job.setCreatedBy(user);
        job.setStatus(Job.JobStatus.ACTIVE);

        // Ensure country is set (auto-detect from location if not provided)
        if (job.getCountry() == null && job.getLocation() != null) {
            String detectedCountry = detectCountryFromLocation(job.getLocation());
            job.setCountry(detectedCountry);
            log.info("Auto-detected country for job: {} -> {}", job.getLocation(), detectedCountry);
        }

        Job savedJob = jobRepository.save(job);

        log.info("Job created successfully: {} by user: {} in country: {}",
                savedJob.getTitle(), user.getEmail(), savedJob.getCountry());

        // Trigger AI candidate search
        aiService.findAndContactCandidates(savedJob);

        return savedJob;
    }

    @Override
    @Transactional
    public Job updateJob(Long jobId, Job jobDetails, User user) {
        Job job = getJobById(jobId);

        // Check ownership
        if (!job.getCreatedBy().getId().equals(user.getId())) {
            throw new RuntimeException("Not authorized to update this job");
        }

        job.setTitle(jobDetails.getTitle());
        job.setDescription(jobDetails.getDescription());
        job.setRequiredSkills(jobDetails.getRequiredSkills());
        job.setExperienceLevel(jobDetails.getExperienceLevel());
        job.setLocation(jobDetails.getLocation());
        job.setEmploymentType(jobDetails.getEmploymentType());
        job.setMinSalary(jobDetails.getMinSalary());
        job.setMaxSalary(jobDetails.getMaxSalary());
        job.setNationalityPreference(jobDetails.getNationalityPreference());
        job.setEducationRequirements(jobDetails.getEducationRequirements());
        job.setSelectedPlatforms(jobDetails.getSelectedPlatforms());
        job.setAutoPlatformSelection(jobDetails.getAutoPlatformSelection());

        // Update country if location changed
        if (!job.getLocation().equals(jobDetails.getLocation())) {
            String detectedCountry = detectCountryFromLocation(jobDetails.getLocation());
            job.setCountry(detectedCountry);
            log.info("Updated country for job {}: {}", jobId, detectedCountry);
        }

        Job updatedJob = jobRepository.save(job);
        log.info("Job updated: {}", updatedJob.getTitle());

        return updatedJob;
    }

    @Override
    @Transactional
    public void deleteJob(Long jobId, User user) {
        Job job = getJobById(jobId);

        if (!job.getCreatedBy().getId().equals(user.getId())) {
            throw new RuntimeException("Not authorized to delete this job");
        }

        jobRepository.delete(job);
        log.info("Job deleted: {} by user: {}", job.getTitle(), user.getEmail());
    }

    @Override
    public Job getJobById(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));
    }

    @Override
    public Page<Job> getUserJobs(Long userId, Pageable pageable) {
        return jobRepository.findByCreatedById(userId, pageable);
    }

    @Override
    public Page<Job> searchJobs(String search, String location, Pageable pageable) {
        return jobRepository.searchJobs(search, location, null, pageable);
    }

    @Override
    public List<Job> getActiveJobs() {
        return jobRepository.findActiveJobs(LocalDateTime.now());
    }

    @Override
    public List<Job> getExpiringJobs() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in7Days = now.plusDays(7);
        return jobRepository.findJobsExpiringBetween(now, in7Days);
    }

    @Override
    public Long getActiveJobsCountByUser(Long userId) {
        return jobRepository.countActiveJobsByUser(userId);
    }

    @Override
    public List<Object[]> getJobStatusStats(Long userId) {
        return jobRepository.countJobsByStatusForUser(userId);
    }

    @Override
    @Transactional
    public void triggerAISearch(Long jobId) {
        Job job = getJobById(jobId);
        aiService.findAndContactCandidates(job);
        log.info("AI search triggered for job: {} in country: {}", job.getTitle(), job.getCountry());
    }

    // NEW: Country-specific methods

    @Override
    public List<Job> getJobsByCountry(String country) {
        return jobRepository.findByCountry(country);
    }

    @Override
    public List<Job> getActiveJobsByCountry(String country) {
        return jobRepository.findActiveJobsByCountry(country);
    }

    @Override
    public Page<Job> getJobsByCountryAndStatus(Long userId, String country, Job.JobStatus status, Pageable pageable) {
        return jobRepository.findJobsByCountryAndStatus(userId, country, status, pageable);
    }

    @Override
    public List<Object[]> getJobCountByCountry() {
        return jobRepository.countJobsByCountry();
    }

    @Override
    @Transactional
    public void detectAndUpdateJobCountries() {
        List<Job> jobsNeedingCountryDetection = jobRepository.findJobsNeedingCountryDetection();

        if (jobsNeedingCountryDetection.isEmpty()) {
            log.info("No jobs need country detection");
            return;
        }

        int updatedCount = 0;
        for (Job job : jobsNeedingCountryDetection) {
            if (job.getLocation() != null) {
                String detectedCountry = detectCountryFromLocation(job.getLocation());
                job.setCountry(detectedCountry);
                jobRepository.save(job);
                updatedCount++;
                log.debug("Updated country for job {}: {} -> {}", job.getId(), job.getLocation(), detectedCountry);
            }
        }

        log.info("Updated country for {} jobs", updatedCount);
    }

    // Country detection helper method
    private String detectCountryFromLocation(String location) {
        if (location == null) return "Global";

        String locationLower = location.toLowerCase();

        if (locationLower.contains("india") || locationLower.contains("delhi") ||
                locationLower.contains("mumbai") || locationLower.contains("bangalore") ||
                locationLower.contains("chennai") || locationLower.contains("hyderabad")) {
            return "India";
        } else if (locationLower.contains("malaysia") || locationLower.contains("kuala") ||
                locationLower.contains("penang") || locationLower.contains("johor")) {
            return "Malaysia";
        } else if (locationLower.contains("dubai") || locationLower.contains("uae") ||
                locationLower.contains("abu dhabi") || locationLower.contains("saudi") ||
                locationLower.contains("riyadh") || locationLower.contains("qatar")) {
            return "Middle East";
        } else if (locationLower.contains("usa") || locationLower.contains("united states") ||
                locationLower.contains("new york") || locationLower.contains("california")) {
            return "USA";
        } else if (locationLower.contains("uk") || locationLower.contains("united kingdom") ||
                locationLower.contains("london")) {
            return "UK";
        } else if (locationLower.contains("singapore")) {
            return "Singapore";
        }

        return "Global";
    }
}