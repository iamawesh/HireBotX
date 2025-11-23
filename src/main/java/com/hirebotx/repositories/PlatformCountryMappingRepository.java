package com.hirebotx.repositories;

import com.hirebotx.entities.PlatformCountryMapping;
import com.hirebotx.entities.JobPlatformIntegration.PlatformName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlatformCountryMappingRepository extends JpaRepository<PlatformCountryMapping, Long> {

    // Find platform mappings for a country
    List<PlatformCountryMapping> findByCountry(String country);

    // Find platform mappings for a country ordered by priority
    List<PlatformCountryMapping> findByCountryOrderByPriorityOrderAsc(String country);

    // Find active platform mappings for a country
    List<PlatformCountryMapping> findByCountryAndIsActiveTrueOrderByPriorityOrderAsc(String country);

    // Find specific platform-country mapping
    Optional<PlatformCountryMapping> findByPlatformNameAndCountry(PlatformName platformName, String country);

    // Find all countries for a platform
    List<PlatformCountryMapping> findByPlatformName(PlatformName platformName);

    // Find active platforms for a country with high coverage
    @Query("SELECT pcm FROM PlatformCountryMapping pcm WHERE " +
            "pcm.country = :country AND pcm.isActive = true AND pcm.coveragePercentage >= :minCoverage " +
            "ORDER BY pcm.priorityOrder ASC")
    List<PlatformCountryMapping> findTopPlatformsForCountry(
            @Param("country") String country,
            @Param("minCoverage") Integer minCoverage);

    // Check if platform is active for a country
    @Query("SELECT CASE WHEN COUNT(pcm) > 0 THEN true ELSE false END " +
            "FROM PlatformCountryMapping pcm WHERE " +
            "pcm.platformName = :platformName AND pcm.country = :country AND pcm.isActive = true")
    Boolean isPlatformActiveForCountry(@Param("platformName") PlatformName platformName,
                                       @Param("country") String country);

    // Get platform effectiveness statistics by country
    @Query("SELECT pcm.country, " +
            "AVG(pcm.avgResponseRate) as avgResponse, " +
            "AVG(pcm.avgCandidateQuality) as avgQuality, " +
            "AVG(pcm.costPerHire) as avgCost " +
            "FROM PlatformCountryMapping pcm WHERE pcm.isActive = true " +
            "GROUP BY pcm.country")
    List<Object[]> getPlatformEffectivenessByCountry();

    // Count platforms by country
    @Query("SELECT pcm.country, COUNT(pcm) FROM PlatformCountryMapping pcm " +
            "WHERE pcm.isActive = true GROUP BY pcm.country")
    List<Object[]> countPlatformsByCountry();

    // Find platforms with best response rates for a country
    @Query("SELECT pcm FROM PlatformCountryMapping pcm WHERE " +
            "pcm.country = :country AND pcm.isActive = true " +
            "ORDER BY pcm.avgResponseRate DESC NULLS LAST")
    List<PlatformCountryMapping> findPlatformsByResponseRate(@Param("country") String country);

}
