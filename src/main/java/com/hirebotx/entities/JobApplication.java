package com.hirebotx.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "job_applications", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"job_id", "candidate_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplication extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    // AI Matching Score
    @Column(name = "match_score")
    private Double matchScore; // 0-100 percentage

    @Column(name = "match_reason", columnDefinition = "TEXT")
    private String matchReason; // AI explanation for match

    @Column(name = "skills_match_percentage")
    private Double skillsMatchPercentage;

    @Column(name = "experience_match_percentage")
    private Double experienceMatchPercentage;

    @Column(name = "location_match_percentage")
    private Double locationMatchPercentage;

    // Application Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    // Contact Information
    @Enumerated(EnumType.STRING)
    @Column(name = "contact_method")
    private ContactMethod contactMethod;

    @Column(name = "contacted_at")
    private LocalDateTime contactedAt;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    @Column(name = "shortlisted_at")
    private LocalDateTime shortlistedAt;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "hired_at")
    private LocalDateTime hiredAt;

    @Column(name = "withdrawn_at")
    private LocalDateTime withdrawnAt;

    // Communication Tracking - EMAIL
    @Column(name = "email_sent")
    private Boolean emailSent = false;

    @Column(name = "email_sent_at")
    private LocalDateTime emailSentAt;

    @Column(name = "email_opened")
    private Boolean emailOpened = false;

    @Column(name = "email_opened_at")
    private LocalDateTime emailOpenedAt;

    // Communication Tracking - WHATSAPP
    @Column(name = "whatsapp_sent")
    private Boolean whatsappSent = false;

    @Column(name = "whatsapp_sent_at")
    private LocalDateTime whatsappSentAt;

    @Column(name = "whatsapp_delivered")
    private Boolean whatsappDelivered = false;

    @Column(name = "whatsapp_read")
    private Boolean whatsappRead = false;

    // Communication Tracking - LINKEDIN
    @Column(name = "linkedin_message_sent")
    private Boolean linkedinMessageSent = false;

    @Column(name = "linkedin_message_sent_at")
    private LocalDateTime linkedinMessageSentAt;

    @Column(name = "linkedin_inmail_sent")
    private Boolean linkedinInmailSent = false;

    @Column(name = "linkedin_inmail_sent_at")
    private LocalDateTime linkedinInmailSentAt;

    @Column(name = "linkedin_message_id")
    private String linkedinMessageId; // LinkedIn message tracking ID

    @Column(name = "linkedin_inmail_id")
    private String linkedinInmailId; // LinkedIn InMail tracking ID

    @Column(name = "linkedin_profile_viewed")
    private Boolean linkedinProfileViewed = false;

    @Column(name = "linkedin_connection_requested")
    private Boolean linkedinConnectionRequested = false;

    // Response Tracking
    @Column(name = "response_received")
    private Boolean responseReceived = false;

    @Column(name = "candidate_interest_level")
    private Integer candidateInterestLevel; // 1-5 scale

    @Column(name = "response_notes", columnDefinition = "TEXT")
    private String responseNotes;

    @Column(name = "platform_contact_attempts")
    private Integer platformContactAttempts = 0;

    @Column(name = "last_platform_contact_at")
    private LocalDateTime lastPlatformContactAt;

    @Column(name = "next_follow_up_at")
    private LocalDateTime nextFollowUpAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @PrePersist
    public void setDefaultValues() {
        if (this.status == null) {
            this.status = ApplicationStatus.AI_MATCHED;
        }
    }

    public enum ApplicationStatus {
        AI_MATCHED,          // Found by AI, not contacted yet
        CONTACTED,           // Initial contact made
        EMAIL_SENT,          // Email sent to candidate
        WHATSAPP_SENT,       // WhatsApp message sent
        LINKEDIN_MESSAGE_SENT, // LinkedIn message sent
        LINKEDIN_INMAIL_SENT,  // LinkedIn InMail sent
        RESPONDED,           // Candidate responded
        INTERESTED,          // Candidate expressed interest
        NOT_INTERESTED,      // Candidate declined
        SHORTLISTED,         // HR shortlisted candidate
        INTERVIEW_SCHEDULED, // Interview scheduled
        INTERVIEWED,         // Interview completed
        REJECTED,            // Rejected by company
        OFFERED,             // Job offer made
        HIRED,               // Candidate hired
        WITHDRAWN            // Candidate withdrew
    }

    public enum ContactMethod {
        EMAIL,
        WHATSAPP,
        SMS,
        LINKEDIN_MESSAGE,
        LINKEDIN_INMAIL,
        MULTI_PLATFORM,      // Multiple methods used
        NOT_CONTACTED
    }

    // Helper methods
    public boolean isContacted() {
        return this.contactedAt != null;
    }

    public boolean hasResponded() {
        return this.respondedAt != null;
    }

    public boolean isActive() {
        return this.status != ApplicationStatus.REJECTED &&
                this.status != ApplicationStatus.HIRED &&
                this.status != ApplicationStatus.WITHDRAWN &&
                this.status != ApplicationStatus.NOT_INTERESTED;
    }

    public void markContacted(ContactMethod method) {
        this.status = ApplicationStatus.CONTACTED;
        this.contactMethod = method;
        this.contactedAt = LocalDateTime.now();
        this.platformContactAttempts = (this.platformContactAttempts == null ? 1 : this.platformContactAttempts + 1);
        this.lastPlatformContactAt = LocalDateTime.now();

        switch (method) {
            case EMAIL -> {
                this.emailSent = true;
                this.emailSentAt = LocalDateTime.now();
            }
            case WHATSAPP -> {
                this.whatsappSent = true;
                this.whatsappSentAt = LocalDateTime.now();
            }
            case LINKEDIN_MESSAGE -> {
                this.linkedinMessageSent = true;
                this.linkedinMessageSentAt = LocalDateTime.now();
            }
            case LINKEDIN_INMAIL -> {
                this.linkedinInmailSent = true;
                this.linkedinInmailSentAt = LocalDateTime.now();
            }
            case MULTI_PLATFORM -> {
                this.emailSent = true;
                this.emailSentAt = LocalDateTime.now();
                this.linkedinMessageSent = true;
                this.linkedinMessageSentAt = LocalDateTime.now();
            }
        }
    }

    public void markResponded(boolean interested, Integer interestLevel, String notes) {
        this.respondedAt = LocalDateTime.now();
        this.responseReceived = true;
        this.candidateInterestLevel = interestLevel;
        this.responseNotes = notes;

        if (interested) {
            this.status = ApplicationStatus.INTERESTED;
        } else {
            this.status = ApplicationStatus.NOT_INTERESTED;
        }
    }

    public void updateStatus(ApplicationStatus newStatus) {
        this.status = newStatus;

        // Automatically set timestamps based on status
        switch (newStatus) {
            case SHORTLISTED -> this.shortlistedAt = LocalDateTime.now();
            case REJECTED -> this.rejectedAt = LocalDateTime.now();
            case HIRED -> this.hiredAt = LocalDateTime.now();
            case WITHDRAWN -> this.withdrawnAt = LocalDateTime.now();
        }
    }

    // Get application duration in days
    public Long getApplicationDurationDays() {
        if (this.getCreatedAt() == null) return null;

        LocalDateTime endDate = LocalDateTime.now();
        if (this.hiredAt != null) endDate = this.hiredAt;
        else if (this.rejectedAt != null) endDate = this.rejectedAt;
        else if (this.withdrawnAt != null) endDate = this.withdrawnAt;

        return java.time.Duration.between(this.getCreatedAt(), endDate).toDays();
    }

    // Check if any contact method was successful
    public boolean wasContacted() {
        return this.emailSent || this.whatsappSent || this.linkedinMessageSent || this.linkedinInmailSent;
    }

    // Get best contact method used
    public ContactMethod getBestContactMethod() {
        if (this.linkedinInmailSent) return ContactMethod.LINKEDIN_INMAIL;
        if (this.linkedinMessageSent) return ContactMethod.LINKEDIN_MESSAGE;
        if (this.whatsappSent) return ContactMethod.WHATSAPP;
        if (this.emailSent) return ContactMethod.EMAIL;
        return ContactMethod.NOT_CONTACTED;
    }
}