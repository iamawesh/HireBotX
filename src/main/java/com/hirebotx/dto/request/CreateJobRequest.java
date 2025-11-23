package com.hirebotx.dto.request;

import com.hirebotx.entities.Job;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateJobRequest {

    @NotBlank(message = "Job title is required")
    private String title;

    @NotBlank(message = "Job description is required")
    private String description;

    private String requiredSkills;

    private Job.ExperienceLevel experienceLevel;

    private String location;

    private Job.EmploymentType employmentType;

    private Double minSalary;

    private Double maxSalary;

    private String currency = "USD";

    private String nationalityPreference;

    private String educationRequirements;

    private String selectedPlatforms;

    private Boolean autoPlatformSelection = true;
}
