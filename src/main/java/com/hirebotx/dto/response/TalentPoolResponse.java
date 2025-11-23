package com.hirebotx.dto.response;

import com.hirebotx.entities.TalentPool;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TalentPoolResponse {

    private boolean success;
    private String message;
    private TalentPoolData data;

    public TalentPoolResponse(boolean success, String message, TalentPool talentPool) {
        this.success = success;
        this.message = message;
        this.data = new TalentPoolData(talentPool);
    }

    @Data
    public static class TalentPoolData {
        private Long id;
        private String name;
        private String description;
        private List<String> skills;
        private TalentPool.ExperienceLevel experienceLevel;
        private String location;
        private String country;
        private Double minMatchScore;
        private Integer maxCandidates;
        private Integer candidateCount;
        private Boolean isActive;
        private Boolean autoRefresh;
        private TalentPool.TalentPoolStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public TalentPoolData(TalentPool talentPool) {
            this.id = talentPool.getId();
            this.name = talentPool.getName();
            this.description = talentPool.getDescription();
            this.skills = talentPool.getSkills();
            this.experienceLevel = talentPool.getExperienceLevel();
            this.location = talentPool.getLocation();
            this.country = talentPool.getCountry();
            this.minMatchScore = talentPool.getMinMatchScore();
            this.maxCandidates = talentPool.getMaxCandidates();
            this.candidateCount = talentPool.getCandidateCount();
            this.isActive = talentPool.getIsActive();
            this.autoRefresh = talentPool.getAutoRefresh();
            this.status = talentPool.getStatus();
            this.createdAt = talentPool.getCreatedAt();
            this.updatedAt = talentPool.getUpdatedAt();
        }
    }
}
