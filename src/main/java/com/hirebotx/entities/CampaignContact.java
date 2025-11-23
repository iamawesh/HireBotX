package com.hirebotx.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "campaign_contacts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CampaignContact extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private AutomatedCampaign campaign;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_application_id")
    private JobApplication jobApplication;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContactStatus status;

    @Column(name = "contact_attempts")
    private Integer contactAttempts = 0;

    @Column(name = "last_contact_at")
    private LocalDateTime lastContactAt;

    @Column(name = "next_contact_at")
    private LocalDateTime nextContactAt;

    @Column(name = "response_received")
    private Boolean responseReceived = false;

    @Column(name = "response_notes", columnDefinition = "TEXT")
    private String responseNotes;

    public enum ContactStatus {
        PENDING,
        CONTACTED,
        RESPONDED,
        FAILED,
        BOUNCED,
        UNSUBSCRIBED
    }
}