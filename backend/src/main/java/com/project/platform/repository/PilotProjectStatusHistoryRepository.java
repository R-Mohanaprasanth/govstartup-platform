package com.project.platform.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.PilotProjectStatusHistory;

public interface PilotProjectStatusHistoryRepository
        extends JpaRepository<PilotProjectStatusHistory, UUID> {

    @EntityGraph(attributePaths = {"changedBy"})
    List<PilotProjectStatusHistory> findByPilotProjectIdOrderByCreatedAtDesc(
            UUID pilotProjectId);
}