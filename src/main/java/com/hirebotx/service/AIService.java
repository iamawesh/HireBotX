package com.hirebotx.service;

import com.hirebotx.entities.Job;
import com.hirebotx.entities.Candidate;
import com.hirebotx.entities.JobApplication;
import java.util.List;

public interface AIService {

    List<Candidate> findMatchingCandidates(Job job);

    Double calculateMatchScore(Candidate candidate, Job job);

    String generateMatchReason(Candidate candidate, Job job);

    void findAndContactCandidates(Job job);

    List<Candidate> searchCandidatesBySkills(List<String> requiredSkills, String location);

    void analyzeCandidateResume(Candidate candidate);

    List<JobApplication> prioritizeApplications(List<JobApplication> applications);
}
