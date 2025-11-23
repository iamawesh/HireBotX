package com.hirebotx.dto.request;

import com.hirebotx.entities.TalentPool;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CreateTalentPoolRequest {

    @NotBlank(message = "Talent pool name is required")
    private String name;

    private String description;

    private List<String> skills = new ArrayList<>();

    private TalentPool.ExperienceLevel experienceLevel;

    private String location;

    private String country;

    private Double minMatchScore = 80.0;

    private Integer maxCandidates = 100;

    private Boolean isActive = true;

    private Boolean autoRefresh = true;

    private TalentPool.TalentPoolStatus status = TalentPool.TalentPoolStatus.DRAFT;
}