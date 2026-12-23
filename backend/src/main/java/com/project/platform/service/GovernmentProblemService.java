package com.project.platform.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.GovernmentProblem;
import com.project.platform.repository.GovernmentProblemRepository;

@Service
@Transactional(readOnly = true)
public class GovernmentProblemService {

    private final GovernmentProblemRepository problemRepository;

    public GovernmentProblemService(
            GovernmentProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    public Optional<GovernmentProblem> findById(UUID problemId) {
        return problemRepository.findById(problemId);
    }

    public List<GovernmentProblem> findByDepartment(UUID departmentId) {
        return problemRepository.findByDepartmentId(departmentId);
    }

    public List<GovernmentProblem> findByStatus(String status) {
        return problemRepository.findByStatus(status.toUpperCase());
    }

    public List<GovernmentProblem> findByDomain(String domain) {
        return problemRepository.findByDomainIgnoreCase(domain);
    }

    public long countAll() {
        return problemRepository.count();
    }

    @Transactional
    public GovernmentProblem save(GovernmentProblem problem) {
        return problemRepository.save(problem);
    }
}