package com.hirebotx.repositories;

import com.hirebotx.entities.SystemConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemConfigurationRepository extends JpaRepository<SystemConfiguration, Long> {

    // Find configuration by key
    Optional<SystemConfiguration> findByConfigKey(String configKey);

    // Check if configuration key exists
    Boolean existsByConfigKey(String configKey);

    // Find configurations by type
    List<SystemConfiguration> findByType(SystemConfiguration.ConfigType type);

    // Find public configurations (visible to all users)
    List<SystemConfiguration> findByIsPublicTrue();

    // Find encrypted configurations
    List<SystemConfiguration> findByIsEncryptedTrue();

    // Find configurations by type and public status
    List<SystemConfiguration> findByTypeAndIsPublic(SystemConfiguration.ConfigType type, Boolean isPublic);

    // Search configurations by key or description
    @Query("SELECT sc FROM SystemConfiguration sc WHERE " +
            "(:search IS NULL OR sc.configKey LIKE %:search% OR sc.description LIKE %:search%) " +
            "AND (:type IS NULL OR sc.type = :type)")
    List<SystemConfiguration> searchConfigurations(@Param("search") String search,
                                                   @Param("type") SystemConfiguration.ConfigType type);

    // Count configurations by type
    @Query("SELECT sc.type, COUNT(sc) FROM SystemConfiguration sc GROUP BY sc.type")
    List<Object[]> countConfigurationsByType();

    // Find configurations that need to be encrypted but aren't
    @Query("SELECT sc FROM SystemConfiguration sc WHERE " +
            "sc.isEncrypted = false " +
            "AND sc.configKey IN ('linkedin.api.key', 'whatsapp.access.token', 'smtp.password', 'jwt.secret')")
    List<SystemConfiguration> findConfigurationsNeedingEncryption();

    // Find configuration by key with case-insensitive search
    @Query("SELECT sc FROM SystemConfiguration sc WHERE LOWER(sc.configKey) = LOWER(:configKey)")
    Optional<SystemConfiguration> findByConfigKeyIgnoreCase(@Param("configKey") String configKey);

    // Find configurations modified by specific user
    List<SystemConfiguration> findByLastModifiedBy(String lastModifiedBy);

    // Find configurations with empty or null values
    @Query("SELECT sc FROM SystemConfiguration sc WHERE sc.configValue IS NULL OR sc.configValue = ''")
    List<SystemConfiguration> findEmptyConfigurations();
}
