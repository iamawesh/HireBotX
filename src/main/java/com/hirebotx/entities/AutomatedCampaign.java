package com.hirebotx.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "automated_campaigns")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AutomatedCampaign extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CampaignStatus status;

    @Column(name = "contact_methods")
    private String contactMethods; // "EMAIL,WHATSAPP,LINKEDIN"

    @Column(name = "max_daily_contacts")
    private Integer maxDailyContacts;

    @Column(name = "min_match_score")
    private Double minMatchScore;

    @Column(name = "auto_send_enabled")
    private Boolean autoSendEnabled;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL)
    @Builder.Default
    private List<CampaignContact> contacts = new ArrayList<>();

    public enum CampaignStatus {
        DRAFT,
        ACTIVE,
        PAUSED,
        COMPLETED,
        STOPPED
    }
}
