package com.hirebotx.dto.response;

import com.hirebotx.entities.AutomatedCampaign;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CampaignResponse {

    private boolean success;
    private String message;
    private CampaignData data;

    public CampaignResponse(boolean success, String message, AutomatedCampaign campaign) {
        this.success = success;
        this.message = message;
        this.data = new CampaignData(campaign);
    }

    @Data
    public static class CampaignData {
        private Long id;
        private String name;
        private AutomatedCampaign.CampaignStatus status;
        private String contactMethods;
        private Integer maxDailyContacts;
        private Double minMatchScore;
        private Boolean autoSendEnabled;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private String jobTitle;
        private Long jobId;
        private Integer contactCount;

        public CampaignData(AutomatedCampaign campaign) {
            this.id = campaign.getId();
            this.name = campaign.getName();
            this.status = campaign.getStatus();
            this.contactMethods = campaign.getContactMethods();
            this.maxDailyContacts = campaign.getMaxDailyContacts();
            this.minMatchScore = campaign.getMinMatchScore();
            this.autoSendEnabled = campaign.getAutoSendEnabled();
            this.startDate = campaign.getStartDate();
            this.endDate = campaign.getEndDate();
            this.createdAt = campaign.getCreatedAt();
            this.updatedAt = campaign.getUpdatedAt();
            this.jobTitle = campaign.getJob() != null ? campaign.getJob().getTitle() : null;
            this.jobId = campaign.getJob() != null ? campaign.getJob().getId() : null;
            this.contactCount = campaign.getContacts() != null ? campaign.getContacts().size() : 0;
        }
    }
}