package com.hirebotx.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "system_configurations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemConfiguration extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_key", unique = true, nullable = false)
    private String configKey;

    @Column(name = "config_value", columnDefinition = "TEXT")
    private String configValue;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConfigType type;

    @Column(name = "is_encrypted")
    private Boolean isEncrypted = false;

    @Column(name = "is_public")
    private Boolean isPublic = false;

    @Column(name = "last_modified_by")
    private String lastModifiedBy;

    public enum ConfigType {
        EMAIL_SETTINGS,           // SMTP settings, email templates
        LINKEDIN_SETTINGS,        // API keys, tokens, limits
        WHATSAPP_SETTINGS,        // WhatsApp Business API settings
        AI_SETTINGS,              // AI model settings, matching thresholds
        GENERAL_SETTINGS,         // System-wide settings
        RATE_LIMITS,              // API rate limits
        NOTIFICATION_SETTINGS,    // Email/SMS notification preferences
        SECURITY_SETTINGS,        // Password policies, session timeout
        INTEGRATION_SETTINGS,     // Third-party integrations
        BACKUP_SETTINGS           // Backup and retention policies
    }

    // Helper method to get value as specific type
    public Integer getValueAsInteger() {
        try {
            return configValue != null ? Integer.parseInt(configValue) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Boolean getValueAsBoolean() {
        return configValue != null ? Boolean.parseBoolean(configValue) : null;
    }

    public Double getValueAsDouble() {
        try {
            return configValue != null ? Double.parseDouble(configValue) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
