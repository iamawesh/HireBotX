package com.hirebotx.service;

import com.hirebotx.entities.TalentPool;
import com.hirebotx.entities.TalentPoolCandidate;
import com.hirebotx.entities.Candidate;
import com.hirebotx.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface TalentPoolService {

    TalentPool createTalentPool(TalentPool talentPool, User user);

    TalentPool updateTalentPool(Long talentPoolId, TalentPool talentPoolDetails, User user);

    void deleteTalentPool(Long talentPoolId, User user);

    TalentPool getTalentPoolById(Long talentPoolId);

    Page<TalentPool> getUserTalentPools(Long userId, Pageable pageable);

    List<TalentPool> searchTalentPools(String search, String country, Pageable pageable);

    void addCandidateToTalentPool(Long talentPoolId, Long candidateId, Double matchScore, String matchReason);

    void removeCandidateFromTalentPool(Long talentPoolId, Long candidateId);

    Page<TalentPoolCandidate> getTalentPoolCandidates(Long talentPoolId, Pageable pageable);

    void refreshTalentPool(Long talentPoolId);

    Map<String, Object> getTalentPoolStats(Long talentPoolId);

    List<Candidate> findCandidatesForTalentPool(TalentPool talentPool);
}