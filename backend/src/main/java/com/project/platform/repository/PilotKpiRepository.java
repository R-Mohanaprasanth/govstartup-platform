package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.PilotKpi;

public interface PilotKpiRepository extends JpaRepository<PilotKpi, UUID> {

    @EntityGraph(attributePaths = {"pilotProject", "createdBy"})
    List<PilotKpi> findByPilotProjectIdOrderByCreatedAtAsc(UUID pilotId);

    @EntityGraph(attributePaths = {"pilotProject", "createdBy"})
    Optional<PilotKpi> findByIdAndPilotProjectId(UUID kpiId, UUID pilotId);

    boolean existsByPilotProjectIdAndNameIgnoreCase(UUID pilotId, String name);

    long countByActive(boolean active);
}