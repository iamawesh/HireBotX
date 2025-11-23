package com.hirebotx.dto.response;

import com.hirebotx.entities.Candidate;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CandidateResponse {

    private boolean success;
    private String message;
    private CandidateData data;

    public CandidateResponse(boolean success, String message, Candidate candidate) {
        this.success = success;
        this.message = message;
        this.data = new CandidateData(candidate);
    }

    @Data
    public static class CandidateData {
        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String location;
        private String country;
        private String nationality;
        private String skills;
        private Candidate.ExperienceLevel experienceLevel;
        private Integer yearsOfExperience;
        private String currentCompany;
        private String currentPosition;
        private Double expectedSalary;
        private Integer noticePeriodDays;
        private String resumeFilePath;
        private String resumeOriginalName;
        private Candidate.CandidateSource source;
        private Candidate.CandidateStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<String> skillsList;
        private String fullName;
        private boolean hasResume;
        private boolean available;

        public CandidateData(Candidate candidate) {
            this.id = candidate.getId();
            this.firstName = candidate.getFirstName();
            this.lastName = candidate.getLastName();
            this.email = candidate.getEmail();
            this.phone = candidate.getPhone();
            this.location = candidate.getLocation();
            this.country = candidate.getCountry();
            this.nationality = candidate.getNationality();
            this.skills = candidate.getSkills();
            this.experienceLevel = candidate.getExperienceLevel();
            this.yearsOfExperience = candidate.getYearsOfExperience();
            this.currentCompany = candidate.getCurrentCompany();
            this.currentPosition = candidate.getCurrentPosition();
            this.expectedSalary = candidate.getExpectedSalary();
            this.noticePeriodDays = candidate.getNoticePeriodDays();
            this.resumeFilePath = candidate.getResumeFilePath();
            this.resumeOriginalName = candidate.getResumeOriginalName();
            this.source = candidate.getSource();
            this.status = candidate.getStatus();
            this.createdAt = candidate.getCreatedAt();
            this.updatedAt = candidate.getUpdatedAt();
            this.skillsList = candidate.getSkillsList();
            this.fullName = candidate.getFullName();
            this.hasResume = candidate.hasResume();
            this.available = candidate.isAvailable();
        }
    }
}