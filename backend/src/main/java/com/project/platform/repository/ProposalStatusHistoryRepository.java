package com.project.platform.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.ProposalStatusHistory;

public interface ProposalStatusHistoryRepository
        extends JpaRepository<ProposalStatusHistory, UUID> {

    @EntityGraph(attributePaths = {"changedBy"})
    List<ProposalStatusHistory> findByProposalIdOrderByCreatedAtDesc(UUID proposalId);
}