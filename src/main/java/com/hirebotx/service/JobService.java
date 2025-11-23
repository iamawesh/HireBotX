package com.hirebotx.service;

import com.hirebotx.entities.Job;
import com.hirebotx.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface JobService {
    Job createJob(Job job, User user);
    Job updateJob(Long jobId, Job jobDetails, User user);
    void deleteJob(Long jobId, User user);
    Job getJobById(Long jobId);
    Page<Job> getUserJobs(Long userId, Pageable pageable);
    Page<Job> searchJobs(String search, String location, Pageable pageable);
    List<Job> getActiveJobs();
    List<Job> getExpiringJobs();
    Long getActiveJobsCountByUser(Long userId);
    List<Object[]> getJobStatusStats(Long userId);
    void triggerAISearch(Long jobId);

    // NEW: Country-specific methods
    List<Job> getJobsByCountry(String country);
    List<Job> getActiveJobsByCountry(String country);
    Page<Job> getJobsByCountryAndStatus(Long userId, String country, Job.JobStatus status, Pageable pageable);
    List<Object[]> getJobCountByCountry();
    void detectAndUpdateJobCountries();
}