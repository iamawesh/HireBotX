package com.hirebotx.dto.response;

import com.hirebotx.entities.JobPlatformIntegration;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PlatformSelectionResponse {

    private boolean success;
    private String message;
    private PlatformData data;

    public PlatformSelectionResponse(boolean success, String message, List<JobPlatformIntegration.PlatformName> platforms, String country) {
        this.success = success;
        this.message = message;
        this.data = new PlatformData(platforms, country);
    }

    @Data
    public static class PlatformData {
        private String country;
        private List<String> selectedPlatforms;
        private List<Map<String, String>> platformDetails;

        public PlatformData(List<JobPlatformIntegration.PlatformName> platforms, String country) {
            this.country = country;
            this.selectedPlatforms = platforms.stream()
                    .map(Enum::name)
                    .toList();

            // Add platform details (you can enhance this with more details)
            this.platformDetails = platforms.stream()
                    .map(platform -> Map.of(
                            "name", platform.name(),
                            "category", getPlatformCategory(platform),
                            "region", getPlatformRegion(platform)
                    ))
                    .toList();
        }

        private String getPlatformCategory(JobPlatformIntegration.PlatformName platform) {
            switch (platform) {
                case LINKEDIN:
                case INDEED:
                case GLASSDOOR:
                    return "GLOBAL";
                case NAUKRI:
                case FOUNDIT:
                    return "INDIA";
                case JOBSTREET:
                case RICE_BOWL:
                    return "MALAYSIA";
                case BAYT:
                case GULFTALENT:
                    return "MIDDLE_EAST";
                case DICE:
                case CAREER_BUILDER:
                    return "USA";
                default:
                    return "SPECIALIZED";
            }
        }

        private String getPlatformRegion(JobPlatformIntegration.PlatformName platform) {
            switch (platform) {
                case NAUKRI:
                case FOUNDIT:
                    return "South Asia";
                case JOBSTREET:
                case RICE_BOWL:
                    return "Southeast Asia";
                case BAYT:
                case GULFTALENT:
                    return "Middle East";
                case DICE:
                case CAREER_BUILDER:
                    return "North America";
                default:
                    return "Global";
            }
        }
    }
}