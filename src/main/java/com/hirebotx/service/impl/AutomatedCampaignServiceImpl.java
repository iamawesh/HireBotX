package com.hirebotx.service.impl;

import com.hirebotx.entities.*;
import com.hirebotx.repositories.AutomatedCampaignRepository;
import com.hirebotx.repositories.CampaignContactRepository;
import com.hirebotx.repositories.JobRepository;
import com.hirebotx.service.AutomatedCampaignService;
import com.hirebotx.service.AIService;
import com.hirebotx.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AutomatedCampaignServiceImpl implements AutomatedCampaignService {

    private final AutomatedCampaignRepository campaignRepository;
    private final CampaignContactRepository campaignContactRepository;
    private final JobRepository jobRepository;
    private final AIService aiService;
    private final EmailService emailService;

    @Override
    @Transactional
    public AutomatedCampaign createCampaign(AutomatedCampaign campaign, User user) {
        Job job = jobRepository.findById(campaign.getJob().getId())
                .orElseThrow(() -> new RuntimeException("Job not found"));

        // Verify job ownership
        if (!job.getCreatedBy().getId().equals(user.getId())) {
            throw new RuntimeException("Not authorized to create campaign for this job");
        }

        campaign.setJob(job);
        campaign.setStatus(AutomatedCampaign.CampaignStatus.DRAFT);

        // Set default values
        if (campaign.getMaxDailyContacts() == null) {
            campaign.setMaxDailyContacts(50);
        }
        if (campaign.getMinMatchScore() == null) {
            campaign.setMinMatchScore(70.0);
        }
        if (campaign.getAutoSendEnabled() == null) {
            campaign.setAutoSendEnabled(true);
        }

        AutomatedCampaign savedCampaign = campaignRepository.save(campaign);
        log.info("Campaign created: {} for job: {}", savedCampaign.getName(), job.getTitle());

        return savedCampaign;
    }

    @Override
    @Transactional
    public AutomatedCampaign updateCampaign(Long campaignId, AutomatedCampaign campaignDetails, User user) {
        AutomatedCampaign campaign = getCampaignById(campaignId);

        // Verify ownership
        if (!campaign.getJob().getCreatedBy().getId().equals(user.getId())) {
            throw new RuntimeException("Not authorized to update this campaign");
        }

        campaign.setName(campaignDetails.getName());
        campaign.setContactMethods(campaignDetails.getContactMethods());
        campaign.setMaxDailyContacts(campaignDetails.getMaxDailyContacts());
        campaign.setMinMatchScore(campaignDetails.getMinMatchScore());
        campaign.setAutoSendEnabled(campaignDetails.getAutoSendEnabled());
        campaign.setStartDate(campaignDetails.getStartDate());
        campaign.setEndDate(campaignDetails.getEndDate());

        AutomatedCampaign updatedCampaign = campaignRepository.save(campaign);
        log.info("Campaign updated: {}", updatedCampaign.getName());

        return updatedCampaign;
    }

    @Override
    @Transactional
    public void deleteCampaign(Long campaignId, User user) {
        AutomatedCampaign campaign = getCampaignById(campaignId);

        if (!campaign.getJob().getCreatedBy().getId().equals(user.getId())) {
            throw new RuntimeException("Not authorized to delete this campaign");
        }

        campaignRepository.delete(campaign);
        log.info("Campaign deleted: {} by user: {}", campaign.getName(), user.getEmail());
    }

    @Override
    public AutomatedCampaign getCampaignById(Long campaignId) {
        return campaignRepository.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found with id: " + campaignId));
    }

    @Override
    public Page<AutomatedCampaign> getUserCampaigns(Long userId, Pageable pageable) {
        return campaignRepository.findByUserId(userId, pageable);
    }

    @Override
    public List<AutomatedCampaign> getActiveCampaigns() {
        return campaignRepository.findActiveCampaigns(LocalDateTime.now());
    }

    @Override
    @Transactional
    public void startCampaign(Long campaignId) {
        AutomatedCampaign campaign = getCampaignById(campaignId);

        if (campaign.getStatus() != AutomatedCampaign.CampaignStatus.DRAFT) {
            throw new RuntimeException("Campaign can only be started from DRAFT status");
        }

        campaign.setStatus(AutomatedCampaign.CampaignStatus.ACTIVE);
        campaign.setStartDate(LocalDateTime.now());

        campaignRepository.save(campaign);

        // Start candidate search and contact process
        startCandidateSearch(campaign);

        log.info("Campaign started: {}", campaign.getName());
    }

    @Override
    @Transactional
    public void pauseCampaign(Long campaignId) {
        AutomatedCampaign campaign = getCampaignById(campaignId);

        if (campaign.getStatus() != AutomatedCampaign.CampaignStatus.ACTIVE) {
            throw new RuntimeException("Only active campaigns can be paused");
        }

        campaign.setStatus(AutomatedCampaign.CampaignStatus.PAUSED);
        campaignRepository.save(campaign);

        log.info("Campaign paused: {}", campaign.getName());
    }

    @Override
    @Transactional
    public void stopCampaign(Long campaignId) {
        AutomatedCampaign campaign = getCampaignById(campaignId);
        campaign.setStatus(AutomatedCampaign.CampaignStatus.STOPPED);
        campaignRepository.save(campaign);

        log.info("Campaign stopped: {}", campaign.getName());
    }

    @Override
    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    @Transactional
    public void processScheduledCampaigns() {
        LocalDateTime now = LocalDateTime.now();

        // Start campaigns that are scheduled to start
        List<AutomatedCampaign> campaignsToStart = campaignRepository.findCampaignsToStart(now);
        for (AutomatedCampaign campaign : campaignsToStart) {
            try {
                startCampaign(campaign.getId());
                log.info("Automatically started scheduled campaign: {}", campaign.getName());
            } catch (Exception e) {
                log.error("Failed to auto-start campaign {}: {}", campaign.getName(), e.getMessage());
            }
        }

        // Stop campaigns that are scheduled to end
        List<AutomatedCampaign> campaignsToStop = campaignRepository.findCampaignsToStop(now);
        for (AutomatedCampaign campaign : campaignsToStop) {
            try {
                stopCampaign(campaign.getId());
                log.info("Automatically stopped expired campaign: {}", campaign.getName());
            } catch (Exception e) {
                log.error("Failed to auto-stop campaign {}: {}", campaign.getName(), e.getMessage());
            }
        }

        // Process active campaigns
        List<AutomatedCampaign> activeCampaigns = getActiveCampaigns();
        for (AutomatedCampaign campaign : activeCampaigns) {
            try {
                processCampaignContacts(campaign);
            } catch (Exception e) {
                log.error("Error processing campaign {}: {}", campaign.getName(), e.getMessage());
            }
        }
    }

    @Override
    public Map<String, Object> getCampaignStats(Long campaignId) {
        AutomatedCampaign campaign = getCampaignById(campaignId);
        Map<String, Object> stats = new HashMap<>();

        // Get contact statistics
        List<Object[]> contactStats = campaignContactRepository.countContactsByStatusForCampaign(campaignId);
        Map<String, Long> statusCounts = new HashMap<>();
        for (Object[] stat : contactStats) {
            statusCounts.put(((CampaignContact.ContactStatus) stat[0]).name(), (Long) stat[1]);
        }

        // Get response statistics
        Object[] responseStats = campaignContactRepository.getCampaignResponseStats(campaignId);
        if (responseStats != null && responseStats.length >= 3) {
            stats.put("totalContacts", responseStats[0]);
            stats.put("responded", responseStats[1]);
            stats.put("positiveResponses", responseStats[2]);

            long totalContacts = (Long) responseStats[0];
            long responded = (Long) responseStats[1];
            double responseRate = totalContacts > 0 ? (responded * 100.0 / totalContacts) : 0.0;
            stats.put("responseRate", String.format("%.1f%%", responseRate));
        }

        stats.put("contactStatus", statusCounts);
        stats.put("campaign", campaign);

        return stats;
    }

    @Override
    public List<AutomatedCampaign> getCampaignsByJob(Long jobId) {
        return campaignRepository.findByJobId(jobId);
    }

    // Private helper methods - FIXED VERSION
    private void startCandidateSearch(AutomatedCampaign campaign) {
        // Use AI service to find matching candidates and calculate match scores
        List<Candidate> matchingCandidates = aiService.findMatchingCandidates(campaign.getJob());

        // Create campaign contacts for matching candidates
        for (Candidate candidate : matchingCandidates) {
            // Calculate match score using AI service
            Double matchScore = aiService.calculateMatchScore(candidate, campaign.getJob());

            if (matchScore >= campaign.getMinMatchScore()) {
                String matchReason = aiService.generateMatchReason(candidate, campaign.getJob());

                CampaignContact contact = CampaignContact.builder()
                        .campaign(campaign)
                        .candidate(candidate)
                        .status(CampaignContact.ContactStatus.PENDING)
                        .contactAttempts(0)
                        .responseReceived(false)
                        .build();

                campaignContactRepository.save(contact);

                log.debug("Added candidate {} to campaign {} with score {}",
                        candidate.getEmail(), campaign.getName(), matchScore);
            }
        }

        log.info("Created {} campaign contacts for campaign: {}",
                campaign.getContacts().size(), campaign.getName());
    }

    private void processCampaignContacts(AutomatedCampaign campaign) {
        // Check daily contact limit
        Long dailyContacts = campaignContactRepository.countDailyContactsForCampaign(
                campaign.getId(), LocalDateTime.now().withHour(0).withMinute(0).withSecond(0));

        if (dailyContacts >= campaign.getMaxDailyContacts()) {
            log.info("Daily contact limit reached for campaign: {}", campaign.getName());
            return;
        }

        // Get pending contacts for this specific campaign
        List<CampaignContact> pendingContacts = campaignContactRepository.findPendingContacts()
                .stream()
                .filter(contact -> contact.getCampaign().getId().equals(campaign.getId()))
                .limit(campaign.getMaxDailyContacts() - dailyContacts)
                .collect(Collectors.toList());

        // Process each contact
        for (CampaignContact contact : pendingContacts) {
            try {
                processContact(contact);
            } catch (Exception e) {
                log.error("Failed to process contact {}: {}", contact.getId(), e.getMessage());
                contact.setStatus(CampaignContact.ContactStatus.FAILED);
                campaignContactRepository.save(contact);
            }
        }

        log.info("Processed {} contacts for campaign: {}", pendingContacts.size(), campaign.getName());
    }

    private void processContact(CampaignContact contact) {
        // Determine contact method based on campaign settings
        String contactMethods = contact.getCampaign().getContactMethods();
        boolean contacted = false;

        if (contactMethods != null) {
            if (contactMethods.contains("EMAIL") && contact.getCandidate().getEmail() != null) {
                sendEmailContact(contact);
                contacted = true;
            }
            if (contactMethods.contains("WHATSAPP") && contact.getCandidate().getPhone() != null) {
                sendWhatsAppContact(contact);
                contacted = true;
            }
            if (contactMethods.contains("LINKEDIN")) {
                sendLinkedInContact(contact);
                contacted = true;
            }
        }

        if (contacted) {
            contact.setStatus(CampaignContact.ContactStatus.CONTACTED);
            contact.setLastContactAt(LocalDateTime.now());
            contact.setContactAttempts(contact.getContactAttempts() + 1);

            campaignContactRepository.save(contact);

            log.info("Contacted candidate {} via campaign {}",
                    contact.getCandidate().getEmail(), contact.getCampaign().getName());
        } else {
            log.warn("No valid contact method for candidate {} in campaign {}",
                    contact.getCandidate().getEmail(), contact.getCampaign().getName());
        }
    }

    private void sendEmailContact(CampaignContact contact) {
        try {
            // Use email service to send contact email
            emailService.sendCandidateContactEmail(
                    contact.getCandidate(),
                    contact.getCampaign().getJob(),
                    null // You can pass a specific template here
            );
            log.info("Email sent to: {}", contact.getCandidate().getEmail());
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", contact.getCandidate().getEmail(), e.getMessage());
            throw new RuntimeException("Email sending failed", e);
        }
    }

    private void sendWhatsAppContact(CampaignContact contact) {
        try {
            // Integrate with WhatsApp Business API
            // This is a placeholder - you would integrate with actual WhatsApp API
            log.info("WhatsApp message sent to: {}", contact.getCandidate().getPhone());

            // Example integration:
            // whatsAppService.sendMessage(contact.getCandidate().getPhone(), messageTemplate);

        } catch (Exception e) {
            log.error("Failed to send WhatsApp to {}: {}", contact.getCandidate().getPhone(), e.getMessage());
            throw new RuntimeException("WhatsApp sending failed", e);
        }
    }

    private void sendLinkedInContact(CampaignContact contact) {
        try {
            // Integrate with LinkedIn Messaging API
            // This is a placeholder - you would integrate with actual LinkedIn API
            log.info("LinkedIn message sent to: {}", contact.getCandidate().getEmail());

            // Example integration:
            // linkedInService.sendMessage(contact.getCandidate(), messageTemplate);

        } catch (Exception e) {
            log.error("Failed to send LinkedIn message to {}: {}", contact.getCandidate().getEmail(), e.getMessage());
            throw new RuntimeException("LinkedIn message sending failed", e);
        }
    }

    // Helper method to get contacts needing follow-up
    public List<CampaignContact> getContactsNeedingFollowUp(Long campaignId) {
        return campaignContactRepository.findContactsNeedingFollowUp(LocalDateTime.now())
                .stream()
                .filter(contact -> contact.getCampaign().getId().equals(campaignId))
                .collect(Collectors.toList());
    }

    // Helper method to get campaign performance metrics
    public Map<String, Object> getCampaignPerformance(Long campaignId) {
        Map<String, Object> performance = new HashMap<>();
        AutomatedCampaign campaign = getCampaignById(campaignId);

        // Basic campaign info
        performance.put("campaignName", campaign.getName());
        performance.put("status", campaign.getStatus());
        performance.put("startDate", campaign.getStartDate());
        performance.put("endDate", campaign.getEndDate());

        // Contact statistics
        List<Object[]> statusCounts = campaignContactRepository.countContactsByStatusForCampaign(campaignId);
        Map<String, Long> contactStats = new HashMap<>();
        for (Object[] stat : statusCounts) {
            contactStats.put(((CampaignContact.ContactStatus) stat[0]).name(), (Long) stat[1]);
        }
        performance.put("contactStats", contactStats);

        // Response rate
        Object[] responseStats = campaignContactRepository.getCampaignResponseStats(campaignId);
        if (responseStats != null && responseStats.length >= 3) {
            long totalContacts = (Long) responseStats[0];
            long responded = (Long) responseStats[1];
            double responseRate = totalContacts > 0 ? (responded * 100.0 / totalContacts) : 0.0;
            performance.put("responseRate", responseRate);
            performance.put("totalContacts", totalContacts);
            performance.put("respondedContacts", responded);
        }

        return performance;
    }
}