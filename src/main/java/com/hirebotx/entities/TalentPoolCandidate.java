package com.hirebotx.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "talent_pool_candidates", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"talent_pool_id", "candidate_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TalentPoolCandidate extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talent_pool_id", nullable = false)
    private TalentPool talentPool;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @Column(name = "match_score")
    private Double matchScore;

    @Column(name = "match_reason", columnDefinition = "TEXT")
    private String matchReason;

    @Enumerated(EnumType.STRING)
    private CandidateSource source;

    @Column(name = "is_available")
    private Boolean isAvailable = true;

    @Column(name = "last_contacted_at")
    private java.time.LocalDateTime lastContactedAt;

    @Column(name = "contact_count")
    private Integer contactCount = 0;

    public enum CandidateSource {
        AI_DISCOVERED, MANUAL_ADDED, FORMER_APPLICANT, REFERRAL
    }

    // Helper methods
    public boolean isHighlyMatched() {
        return matchScore != null && matchScore >= 85.0;
    }

    public void incrementContactCount() {
        this.contactCount = (this.contactCount == null ? 1 : this.contactCount + 1);
        this.lastContactedAt = java.time.LocalDateTime.now();
    }
}