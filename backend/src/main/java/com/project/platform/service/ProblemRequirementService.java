package com.project.platform.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.ProblemRequirement;
import com.project.platform.repository.ProblemRequirementRepository;

@Service
@Transactional(readOnly = true)
public class ProblemRequirementService {

    private final ProblemRequirementRepository requirementRepository;

    public ProblemRequirementService(
            ProblemRequirementRepository requirementRepository) {
        this.requirementRepository = requirementRepository;
    }

    public List<ProblemRequirement> findByProblemId(UUID problemId) {
        return requirementRepository.findByProblemId(problemId);
    }

    public List<ProblemRequirement> findMandatoryRequirements(UUID problemId) {
        return requirementRepository.findByProblemIdAndMandatory(
                problemId, true);
    }

    @Transactional
    public ProblemRequirement save(ProblemRequirement requirement) {
        return requirementRepository.save(requirement);
    }
}