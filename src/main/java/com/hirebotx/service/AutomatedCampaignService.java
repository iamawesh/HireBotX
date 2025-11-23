package com.hirebotx.service;

import com.hirebotx.entities.AutomatedCampaign;
import com.hirebotx.entities.Job;
import com.hirebotx.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface AutomatedCampaignService {

    AutomatedCampaign createCampaign(AutomatedCampaign campaign, User user);

    AutomatedCampaign updateCampaign(Long campaignId, AutomatedCampaign campaignDetails, User user);

    void deleteCampaign(Long campaignId, User user);

    AutomatedCampaign getCampaignById(Long campaignId);

    Page<AutomatedCampaign> getUserCampaigns(Long userId, Pageable pageable);

    List<AutomatedCampaign> getActiveCampaigns();

    void startCampaign(Long campaignId);

    void pauseCampaign(Long campaignId);

    void stopCampaign(Long campaignId);

    void processScheduledCampaigns();

    Map<String, Object> getCampaignStats(Long campaignId);

    List<AutomatedCampaign> getCampaignsByJob(Long jobId);
}