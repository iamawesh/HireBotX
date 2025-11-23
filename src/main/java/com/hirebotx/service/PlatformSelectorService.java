package com.hirebotx.service;

import com.hirebotx.entities.Job;
import com.hirebotx.entities.JobPlatformIntegration.PlatformName;

import java.util.List;
import java.util.Map;

public interface PlatformSelectorService {
    List<PlatformName> getPlatformsForJob(Job job);
    List<PlatformName> getPlatformsForCountry(String country);
    boolean isPlatformActiveForCountry(PlatformName platform, String country);
    List<String> getSupportedCountries();
    List<PlatformName> getGlobalPlatforms();
    Map<String, List<PlatformName>> getCountryPlatformMap();
}