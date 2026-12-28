package com.project.platform.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.ProposalAiAnalysis;

public interface ProposalAiAnalysisRepository
        extends JpaRepository<ProposalAiAnalysis, UUID> {

    List<ProposalAiAnalysis> findByProposal_IdOrderByCreatedAtDesc(UUID proposalId);
}
