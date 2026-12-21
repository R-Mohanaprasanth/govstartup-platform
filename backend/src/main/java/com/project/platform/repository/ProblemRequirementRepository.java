package com.project.platform.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.ProblemRequirement;

public interface ProblemRequirementRepository
        extends JpaRepository<ProblemRequirement, UUID> {

    List<ProblemRequirement> findByProblemId(UUID problemId);

    List<ProblemRequirement> findByProblemIdAndMandatory(
            UUID problemId, Boolean mandatory);
}