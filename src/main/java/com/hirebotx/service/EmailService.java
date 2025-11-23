package com.hirebotx.service;

import com.hirebotx.entities.Candidate;
import com.hirebotx.entities.Job;
import com.hirebotx.entities.EmailTemplate;

public interface EmailService {

    void sendCandidateContactEmail(Candidate candidate, Job job, EmailTemplate template);

    void sendInterviewInvite(Candidate candidate, Job job, String interviewDetails);

    void sendOfferLetter(Candidate candidate, Job job, String offerDetails);

    void sendRejectionEmail(Candidate candidate, Job job);

    void sendWelcomeEmail(Candidate candidate);

    boolean testEmailConfiguration();
}