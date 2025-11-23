package com.hirebotx.dto.response;

import com.hirebotx.entities.JobApplication;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApplicationResponse {

    private boolean success;
    private String message;
    private ApplicationData data;

    public ApplicationResponse(boolean success, String message, JobApplication application) {
        this.success = success;
        this.message = message;
        this.data = new ApplicationData(application);
    }

    @Data
    public static class ApplicationData {
        private Long id;
        private Double matchScore;
        private String matchReason;
        private Double skillsMatchPercentage;
        private Double experienceMatchPercentage;
        private Double locationMatchPercentage;
        private JobApplication.ApplicationStatus status;
        private JobApplication.ContactMethod contactMethod;
        private LocalDateTime contactedAt;
        private LocalDateTime respondedAt;
        private Boolean responseReceived;
        private Integer candidateInterestLevel;
        private String responseNotes;
        private Integer platformContactAttempts;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        // Candidate info
        private String candidateName;
        private String candidateEmail;
        private String candidatePhone;
        private String candidateLocation;

        // Job info
        private String jobTitle;
        private String companyName;

        public ApplicationData(JobApplication application) {
            this.id = application.getId();
            this.matchScore = application.getMatchScore();
            this.matchReason = application.getMatchReason();
            this.skillsMatchPercentage = application.getSkillsMatchPercentage();
            this.experienceMatchPercentage = application.getExperienceMatchPercentage();
            this.locationMatchPercentage = application.getLocationMatchPercentage();
            this.status = application.getStatus();
            this.contactMethod = application.getContactMethod();
            this.contactedAt = application.getContactedAt();
            this.respondedAt = application.getRespondedAt();
            this.responseReceived = application.getResponseReceived();
            this.candidateInterestLevel = application.getCandidateInterestLevel();
            this.responseNotes = application.getResponseNotes();
            this.platformContactAttempts = application.getPlatformContactAttempts();
            this.createdAt = application.getCreatedAt();
            this.updatedAt = application.getUpdatedAt();

            // Populate candidate info
            if (application.getCandidate() != null) {
                this.candidateName = application.getCandidate().getFullName();
                this.candidateEmail = application.getCandidate().getEmail();
                this.candidatePhone = application.getCandidate().getPhone();
                this.candidateLocation = application.getCandidate().getLocation();
            }

            // Populate job info
            if (application.getJob() != null) {
                this.jobTitle = application.getJob().getTitle();
                if (application.getJob().getCreatedBy() != null) {
                    this.companyName = application.getJob().getCreatedBy().getCompanyName();
                }
            }
        }
    }
}
