package com.hirebotx.dto.response;

import com.hirebotx.entities.Job;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobResponse {

    private boolean success;
    private String message;
    private JobData data;

    public JobResponse(boolean success, String message, Job job) {
        this.success = success;
        this.message = message;
        this.data = new JobData(job);
    }

    @Data
    public static class JobData {
        private Long id;
        private String title;
        private String description;
        private String requiredSkills;
        private Job.ExperienceLevel experienceLevel;
        private String location;
        private String country;
        private Job.EmploymentType employmentType;
        private Double minSalary;
        private Double maxSalary;
        private String currency;
        private String nationalityPreference;
        private String educationRequirements;
        private Job.JobStatus status;
        private LocalDateTime expiresAt;
        private String selectedPlatforms;
        private Boolean autoPlatformSelection;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private String createdBy;

        public JobData(Job job) {
            this.id = job.getId();
            this.title = job.getTitle();
            this.description = job.getDescription();
            this.requiredSkills = job.getRequiredSkills();
            this.experienceLevel = job.getExperienceLevel();
            this.location = job.getLocation();
            this.country = job.getCountry();
            this.employmentType = job.getEmploymentType();
            this.minSalary = job.getMinSalary();
            this.maxSalary = job.getMaxSalary();
            this.currency = job.getCurrency();
            this.nationalityPreference = job.getNationalityPreference();
            this.educationRequirements = job.getEducationRequirements();
            this.status = job.getStatus();
            this.expiresAt = job.getExpiresAt();
            this.selectedPlatforms = job.getSelectedPlatforms();
            this.autoPlatformSelection = job.getAutoPlatformSelection();
            this.createdAt = job.getCreatedAt();
            this.updatedAt = job.getUpdatedAt();
            this.createdBy = job.getCreatedBy() != null ? job.getCreatedBy().getFullName() : null;
        }
    }
}