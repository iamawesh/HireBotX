package com.hirebotx.service.impl;

import com.hirebotx.entities.Candidate;
import com.hirebotx.entities.Job;
import com.hirebotx.entities.EmailTemplate;
import com.hirebotx.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Override
    public void sendCandidateContactEmail(Candidate candidate, Job job, EmailTemplate template) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Set email details
            helper.setTo(candidate.getEmail());
            helper.setSubject("Exciting Opportunity: " + job.getTitle());

            // Prepare template variables
            Map<String, Object> variables = new HashMap<>();
            variables.put("candidateName", candidate.getFirstName());
            variables.put("jobTitle", job.getTitle());
            variables.put("companyName", job.getCreatedBy().getCompanyName());
            variables.put("jobDescription", job.getDescription());

            // Create Thymeleaf context
            Context context = new Context();
            context.setVariables(variables);

            // Process template
            String htmlContent = templateEngine.process("candidate-contact-email", context);
            helper.setText(htmlContent, true);

            // Send email
            mailSender.send(message);

            log.info("Contact email sent to candidate: {} for job: {}",
                    candidate.getEmail(), job.getTitle());

        } catch (MessagingException e) {
            log.error("Failed to send email to candidate: {}", candidate.getEmail(), e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendInterviewInvite(Candidate candidate, Job job, String interviewDetails) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(candidate.getEmail());
            helper.setSubject("Interview Invitation: " + job.getTitle());

            Map<String, Object> variables = new HashMap<>();
            variables.put("candidateName", candidate.getFirstName());
            variables.put("jobTitle", job.getTitle());
            variables.put("companyName", job.getCreatedBy().getCompanyName());
            variables.put("interviewDetails", interviewDetails);

            Context context = new Context();
            context.setVariables(variables);

            String htmlContent = templateEngine.process("interview-invite-email", context);
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("Interview invite sent to candidate: {}", candidate.getEmail());

        } catch (MessagingException e) {
            log.error("Failed to send interview invite to: {}", candidate.getEmail(), e);
            throw new RuntimeException("Failed to send interview invite", e);
        }
    }

    @Override
    public void sendOfferLetter(Candidate candidate, Job job, String offerDetails) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(candidate.getEmail());
            helper.setSubject("Job Offer: " + job.getTitle() + " at " + job.getCreatedBy().getCompanyName());

            Map<String, Object> variables = new HashMap<>();
            variables.put("candidateName", candidate.getFirstName());
            variables.put("jobTitle", job.getTitle());
            variables.put("companyName", job.getCreatedBy().getCompanyName());
            variables.put("offerDetails", offerDetails);

            Context context = new Context();
            context.setVariables(variables);

            String htmlContent = templateEngine.process("offer-letter-email", context);
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("Offer letter sent to candidate: {}", candidate.getEmail());

        } catch (MessagingException e) {
            log.error("Failed to send offer letter to: {}", candidate.getEmail(), e);
            throw new RuntimeException("Failed to send offer letter", e);
        }
    }

    @Override
    public void sendRejectionEmail(Candidate candidate, Job job) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(candidate.getEmail());
            helper.setSubject("Update on Your Application: " + job.getTitle());

            Map<String, Object> variables = new HashMap<>();
            variables.put("candidateName", candidate.getFirstName());
            variables.put("jobTitle", job.getTitle());
            variables.put("companyName", job.getCreatedBy().getCompanyName());

            Context context = new Context();
            context.setVariables(variables);

            String htmlContent = templateEngine.process("rejection-email", context);
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("Rejection email sent to candidate: {}", candidate.getEmail());

        } catch (MessagingException e) {
            log.error("Failed to send rejection email to: {}", candidate.getEmail(), e);
            throw new RuntimeException("Failed to send rejection email", e);
        }
    }

    @Override
    public void sendWelcomeEmail(Candidate candidate) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(candidate.getEmail());
            helper.setSubject("Welcome to HireBotX - Your Profile is Live!");

            Map<String, Object> variables = new HashMap<>();
            variables.put("candidateName", candidate.getFirstName());

            Context context = new Context();
            context.setVariables(variables);

            String htmlContent = templateEngine.process("welcome-email", context);
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("Welcome email sent to candidate: {}", candidate.getEmail());

        } catch (MessagingException e) {
            log.error("Failed to send welcome email to: {}", candidate.getEmail(), e);
            throw new RuntimeException("Failed to send welcome email", e);
        }
    }

    @Override
    public boolean testEmailConfiguration() {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo("test@example.com");
            helper.setSubject("HireBotX - Email Configuration Test");
            helper.setText("This is a test email from HireBotX. If you receive this, your email configuration is working correctly.");

            mailSender.send(message);
            log.info("Email configuration test successful");
            return true;

        } catch (Exception e) {
            log.error("Email configuration test failed", e);
            return false;
        }
    }
}
