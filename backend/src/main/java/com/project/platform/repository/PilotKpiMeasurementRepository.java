package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.PilotKpiMeasurement;

public interface PilotKpiMeasurementRepository
        extends JpaRepository<PilotKpiMeasurement, UUID> {

    @EntityGraph(attributePaths = {
        "kpi", "kpi.pilotProject", "submittedBy", "reviewedBy"
    })
    List<PilotKpiMeasurement> findByKpiIdOrderByMeasurementDateDescCreatedAtDesc(
            UUID kpiId);

    @EntityGraph(attributePaths = {
        "kpi", "kpi.pilotProject", "submittedBy", "reviewedBy"
    })
    Optional<PilotKpiMeasurement> findByIdAndKpiId(
            UUID measurementId, UUID kpiId);

    long countByKpiIdAndStatus(UUID kpiId, String status);

    long countByStatus(String status);
}