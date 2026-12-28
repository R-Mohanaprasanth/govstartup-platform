package com.project.platform.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.PilotMilestoneStatusHistory;

public interface PilotMilestoneStatusHistoryRepository
        extends JpaRepository<PilotMilestoneStatusHistory, UUID> {

    @EntityGraph(attributePaths = {"changedBy"})
    List<PilotMilestoneStatusHistory>
    findByMilestoneIdOrderByCreatedAtDesc(UUID milestoneId);
}