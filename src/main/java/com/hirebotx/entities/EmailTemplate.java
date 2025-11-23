package com.hirebotx.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "email_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailTemplate extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String subject;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TemplateType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User createdBy;

    @Column(name = "is_default")
    private Boolean isDefault = false;

    @Column(name = "variables_used")
    private String variablesUsed; // {candidateName}, {jobTitle}, etc.

    public enum TemplateType {
        CANDIDATE_CONTACT,
        INTERVIEW_INVITE,
        OFFER_LETTER,
        REJECTION,
        FOLLOW_UP
    }
}
