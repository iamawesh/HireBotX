package com.hirebotx.dto.request;

import com.hirebotx.entities.AutomatedCampaign;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateCampaignRequest {

    @NotNull(message = "Job ID is required")
    private Long jobId;

    @NotBlank(message = "Campaign name is required")
    private String name;

    private AutomatedCampaign.CampaignStatus status = AutomatedCampaign.CampaignStatus.DRAFT;

    private String contactMethods; // "EMAIL,WHATSAPP,LINKEDIN"

    private Integer maxDailyContacts = 50;

    private Double minMatchScore = 70.0;

    private Boolean autoSendEnabled = true;

    private LocalDateTime startDate;

    private LocalDateTime endDate;
}