package com.hirebotx.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "platform_country_mappings", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"platform_name", "country"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformCountryMapping extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform_name", nullable = false)
    private JobPlatformIntegration.PlatformName platformName;

    @Column(nullable = false)
    private String country;

    @Column(name = "priority_order")
    private Integer priorityOrder;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "coverage_percentage")
    private Integer coveragePercentage;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Platform effectiveness metrics
    @Column(name = "avg_response_rate")
    private Double avgResponseRate;

    @Column(name = "avg_candidate_quality")
    private Double avgCandidateQuality;

    @Column(name = "cost_per_hire")
    private Double costPerHire;

    @PrePersist
    public void setDefaultValues() {
        if (this.priorityOrder == null) {
            this.priorityOrder = 999; // Default low priority
        }
    }
}
