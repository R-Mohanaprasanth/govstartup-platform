package com.project.platform.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.PilotKpiMeasurementHistory;

public interface PilotKpiMeasurementHistoryRepository
        extends JpaRepository<PilotKpiMeasurementHistory, UUID> {

    @EntityGraph(attributePaths = {"changedBy"})
    List<PilotKpiMeasurementHistory> findByMeasurementIdOrderByCreatedAtDesc(
            UUID measurementId);
}