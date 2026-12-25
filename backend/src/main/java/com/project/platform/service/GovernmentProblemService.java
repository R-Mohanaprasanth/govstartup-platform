package com.project.platform.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.GovernmentProblem;
import com.project.platform.repository.GovernmentProblemRepository;
import com.project.platform.semantic.service.SemanticEmbeddingService;

@Service
@Transactional(readOnly = true)
public class GovernmentProblemService {

    private final GovernmentProblemRepository problemRepository;
    private final SemanticEmbeddingService embeddingService;

    public GovernmentProblemService(
            GovernmentProblemRepository problemRepository,
            SemanticEmbeddingService embeddingService) {
        this.problemRepository = problemRepository;
        this.embeddingService = embeddingService;
    }

    public Optional<GovernmentProblem> findById(UUID problemId) {
        return problemRepository.findById(problemId);
    }

    public Optional<GovernmentProblem> findByIdAndDepartmentId(
            UUID problemId, UUID departmentId) {
        return problemRepository.findByIdAndDepartmentId(
                problemId, departmentId);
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
        GovernmentProblem saved = problemRepository.save(problem);

        String sourceText = String.join(" ",
                saved.getTitle(),
                saved.getDescription(),
                saved.getDomain()
        );

        embeddingService.generateAndSave(
                "GOVERNMENT_PROBLEM",
                saved.getId(),
                sourceText
        );

        return saved;
    }
}