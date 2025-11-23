package com.hirebotx.repositories;

import com.hirebotx.entities.EmailTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Long> {

    // Find template by name
    Optional<EmailTemplate> findByName(String name);

    // Find templates by type
    List<EmailTemplate> findByType(EmailTemplate.TemplateType type);

    // Find templates by user (creator)
    List<EmailTemplate> findByCreatedById(Long userId);

    // Find default templates
    List<EmailTemplate> findByIsDefaultTrue();

    // Find default template by type
    Optional<EmailTemplate> findByIsDefaultTrueAndType(EmailTemplate.TemplateType type);

    // Find templates by type and user
    List<EmailTemplate> findByTypeAndCreatedById(EmailTemplate.TemplateType type, Long userId);

    // Search templates by name or subject
    @Query("SELECT et FROM EmailTemplate et WHERE " +
            "(:search IS NULL OR et.name LIKE %:search% OR et.subject LIKE %:search%) " +
            "AND (:type IS NULL OR et.type = :type)")
    List<EmailTemplate> searchTemplates(@Param("search") String search,
                                        @Param("type") EmailTemplate.TemplateType type);

    // Count templates by type
    @Query("SELECT et.type, COUNT(et) FROM EmailTemplate et GROUP BY et.type")
    List<Object[]> countTemplatesByType();

    // Find templates used in automated campaigns
    @Query("SELECT DISTINCT et FROM EmailTemplate et " +
            "JOIN AutomatedCampaign ac ON ac.emailTemplate.id = et.id")
    List<EmailTemplate> findTemplatesUsedInCampaigns();

    // Check if template name exists for user
    @Query("SELECT CASE WHEN COUNT(et) > 0 THEN true ELSE false END " +
            "FROM EmailTemplate et WHERE et.name = :name AND et.createdBy.id = :userId")
    Boolean existsByNameAndUserId(@Param("name") String name, @Param("userId") Long userId);
}
