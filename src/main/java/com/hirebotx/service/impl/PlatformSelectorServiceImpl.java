package com.hirebotx.service.impl;

import com.hirebotx.entities.Job;
import com.hirebotx.entities.JobPlatformIntegration.PlatformName;
import com.hirebotx.entities.PlatformCountryMapping;
import com.hirebotx.repositories.PlatformCountryMappingRepository;
import com.hirebotx.service.PlatformSelectorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlatformSelectorServiceImpl implements PlatformSelectorService {

    private final PlatformCountryMappingRepository platformCountryMappingRepository;

    @Override
    public List<PlatformName> getPlatformsForJob(Job job) {
        String country = job.getCountry();

        log.info("Selecting platforms for job: {} in country: {}", job.getTitle(), country);

        // Get platforms for the job's country
        List<PlatformName> platforms = getPlatformsForCountry(country);

        log.info("Selected {} platforms for job {} in {}: {}",
                platforms.size(), job.getTitle(), country, platforms);

        return platforms;
    }

    @Override
    public List<PlatformName> getPlatformsForCountry(String country) {
        if (country == null || country.trim().isEmpty()) {
            log.warn("Country is null or empty, using global platforms");
            return getGlobalPlatforms();
        }

        // Try to get platforms from database first
        List<PlatformCountryMapping> mappings = platformCountryMappingRepository
                .findByCountryAndIsActiveTrueOrderByPriorityOrderAsc(country);

        if (!mappings.isEmpty()) {
            List<PlatformName> platforms = mappings.stream()
                    .map(PlatformCountryMapping::getPlatformName)
                    .toList();
            log.debug("Found {} platform mappings for country: {}", platforms.size(), country);
            return platforms;
        }

        // Fallback to hardcoded country-platform map
        List<PlatformName> platforms = getHardcodedPlatformsForCountry(country);
        log.debug("Using hardcoded platforms for country {}: {}", country, platforms);

        return platforms;
    }

    @Override
    public boolean isPlatformActiveForCountry(PlatformName platform, String country) {
        return platformCountryMappingRepository.isPlatformActiveForCountry(platform, country);
    }

    @Override
    public List<String> getSupportedCountries() {
        // Get from database first
        List<Object[]> countryCounts = platformCountryMappingRepository.countPlatformsByCountry();
        if (!countryCounts.isEmpty()) {
            return countryCounts.stream()
                    .map(obj -> (String) obj[0])
                    .toList();
        }

        // Fallback to hardcoded countries
        return new ArrayList<>(getCountryPlatformMap().keySet());
    }

    @Override
    public List<PlatformName> getGlobalPlatforms() {
        return Arrays.asList(
                PlatformName.LINKEDIN,
                PlatformName.INDEED,
                PlatformName.GLASSDOOR
        );
    }

    @Override
    public Map<String, List<PlatformName>> getCountryPlatformMap() {
        Map<String, List<PlatformName>> countryPlatforms = new HashMap<>();

        // India - Focus on local platforms
        countryPlatforms.put("India", Arrays.asList(
                PlatformName.NAUKRI,      // #1 in India - MUST HAVE
                PlatformName.LINKEDIN,    // Professionals & IT
                PlatformName.INDEED,      // Aggregator with good reach
                PlatformName.FOUNDIT      //2 in India - good backup
        ));

        // Malaysia - Local platforms first
        countryPlatforms.put("Malaysia", Arrays.asList(
                PlatformName.JOBSTREET,   // #1 in Malaysia - MUST HAVE
                PlatformName.LINKEDIN,    // Professionals
                PlatformName.INDEED,      // Growing in Malaysia
                PlatformName.RICE_BOWL    // Local platform
        ));

        // Middle East - Regional specialists
        countryPlatforms.put("Middle East", Arrays.asList(
                PlatformName.BAYT,        // #1 in Middle East - MUST HAVE
                PlatformName.LINKEDIN,    // Expats & professionals
                PlatformName.GULFTALENT,  // Premium candidates
                PlatformName.NAUKRIGULF   // Indian expats in Gulf
        ));

        // USA - Global platforms work well
        countryPlatforms.put("USA", Arrays.asList(
                PlatformName.LINKEDIN,    // Professionals nationwide
                PlatformName.INDEED,      // Largest job aggregator
                PlatformName.GLASSDOOR,  // Company reviews & salaries
                PlatformName.DICE        // Tech specialization
        ));

        // UK - Similar to USA
        countryPlatforms.put("UK", Arrays.asList(
                PlatformName.LINKEDIN,    // Professionals
                PlatformName.INDEED,      // Strong UK presence
                PlatformName.GLASSDOOR    // Company insights
        ));

        // Singapore - Mix of global and regional
        countryPlatforms.put("Singapore", Arrays.asList(
                PlatformName.LINKEDIN,    // Professionals
                PlatformName.JOBSTREET,   // Southeast Asia coverage
                PlatformName.INDEED       // Global aggregator
        ));

        // Global fallback
        countryPlatforms.put("Global", getGlobalPlatforms());

        return countryPlatforms;
    }

    // Helper method for hardcoded platform selection
    private List<PlatformName> getHardcodedPlatformsForCountry(String country) {
        Map<String, List<PlatformName>> countryMap = getCountryPlatformMap();

        // Exact match
        if (countryMap.containsKey(country)) {
            return countryMap.get(country);
        }

        // Case-insensitive match
        String countryLower = country.toLowerCase();
        for (Map.Entry<String, List<PlatformName>> entry : countryMap.entrySet()) {
            if (entry.getKey().toLowerCase().contains(countryLower) ||
                    countryLower.contains(entry.getKey().toLowerCase())) {
                log.debug("Found partial country match: {} -> {}", country, entry.getKey());
                return entry.getValue();
            }
        }

        // Region-based matching
        if (countryLower.contains("india") || countryLower.contains("delhi") ||
                countryLower.contains("mumbai") || countryLower.contains("bangalore")) {
            return countryMap.get("India");
        } else if (countryLower.contains("malaysia") || countryLower.contains("kuala")) {
            return countryMap.get("Malaysia");
        } else if (countryLower.contains("dubai") || countryLower.contains("uae") ||
                countryLower.contains("saudi") || countryLower.contains("qatar")) {
            return countryMap.get("Middle East");
        } else if (countryLower.contains("usa") || countryLower.contains("united states")) {
            return countryMap.get("USA");
        } else if (countryLower.contains("uk") || countryLower.contains("united kingdom")) {
            return countryMap.get("UK");
        } else if (countryLower.contains("singapore")) {
            return countryMap.get("Singapore");
        }

        // Final fallback
        log.warn("No platform mapping found for country: {}, using global platforms", country);
        return getGlobalPlatforms();
    }

    // Utility method to log platform selection details
    public void logPlatformSelectionDetails(Job job, List<PlatformName> selectedPlatforms) {
        log.info("=== PLATFORM SELECTION SUMMARY ===");
        log.info("Job: {}", job.getTitle());
        log.info("Country: {}", job.getCountry());
        log.info("Location: {}", job.getLocation());
        log.info("Selected Platforms: {}", selectedPlatforms);
        log.info("Platform Count: {}", selectedPlatforms.size());
        log.info("Auto-Selection: {}", job.getAutoPlatformSelection());
        log.info("=================================");
    }

    // Method to validate platform selection
    public boolean validatePlatformSelection(Job job, List<PlatformName> platforms) {
        if (platforms == null || platforms.isEmpty()) {
            log.error("No platforms selected for job: {}", job.getTitle());
            return false;
        }

        if (platforms.size() > 5) {
            log.warn("Too many platforms selected for job {}: {}", job.getTitle(), platforms.size());
        }

        // Check if platforms match the job's country
        String country = job.getCountry();
        for (PlatformName platform : platforms) {
            if (!isPlatformRelevantForCountry(platform, country)) {
                log.warn("Platform {} may not be relevant for country {}", platform, country);
            }
        }

        return true;
    }

    private boolean isPlatformRelevantForCountry(PlatformName platform, String country) {
        // Basic relevance check
        switch (platform) {
            case NAUKRI:
            case FOUNDIT:
                return "India".equals(country);
            case JOBSTREET:
            case RICE_BOWL:
                return "Malaysia".equals(country) || "Singapore".equals(country);
            case BAYT:
            case GULFTALENT:
            case NAUKRIGULF:
                return "Middle East".equals(country);
            case DICE:
                return "USA".equals(country);
            default:
                return true; // Global platforms are always relevant
        }
    }
}